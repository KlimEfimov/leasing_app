package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.entities.ContractStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.ContractMapper;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.repositories.ContractFileRepository;
import ru.bell.javaBellSchoolMay25.repositories.ContractRepository;
import ru.bell.javaBellSchoolMay25.validation.contract.ContractCreateValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final ContractCreateValidator contractCreateValidator;
    private final ContractRepository contractRepository;
    private final ContractFileRepository contractFileRepository;
    private final CarRepository carRepository;
    private final ContractMapper contractMapper;
    private final AmqpTemplate amqpTemplate;

    @Value("${spring.rabbitmq.template.exchange}")
    private final String exchangeName;
    @Value("${rabbitmq.routing-key.contract}")
    private final String contractRoutingKey;
    @Value("${rabbitmq.routing-key.car}")
    private final String carRoutingKey;


    public void save(ContractCreateDto contractCreateDto) {
        contractCreateValidator.validateForCreate(contractCreateDto);
        Contract contract = contractMapper.mapToEntity(contractCreateDto);
        contract.setStatus(ContractStatus.ACTIVE);
        amqpTemplate.convertAndSend(exchangeName, contractRoutingKey, contract);
        Car car = carRepository.findByVin(contract.getCar().getVin()).orElseThrow();
        car.setStatus(CarStatus.LEASED);
        amqpTemplate.convertAndSend(exchangeName, carRoutingKey, car);
    }

    public List<ContractResponseDto> getAllActive() {
        List<Contract> activeContracts = contractRepository.findAllByStatus(ContractStatus.ACTIVE);
        for (Contract contract : activeContracts) {
            Contract fileContract = contractFileRepository.findByContractNumber(contract.getContractNumber());
            if (!contract.equals(fileContract)) contractFileRepository.save(contract);
        }
        return activeContracts
                .stream()
                .map(contract -> contractMapper.mapToResponseDto(contract, calculateMonthlyPayment(contract)))
                .toList();
    }

    public List<ContractResponseDto> getByClientId(Long clientId) {
        List<Contract> clientContracts = contractRepository.findAllByClient_Id(clientId);
        for (Contract contract : clientContracts) {
            Contract fileContract = contractFileRepository.findByContractNumber(contract.getContractNumber());
            if (!contract.equals(fileContract)) contractFileRepository.save(contract);
        }
        return clientContracts
                .stream()
                .map(contract -> contractMapper.mapToResponseDto(contract, calculateMonthlyPayment(contract)))
                .toList();
    }

    public static BigDecimal calculateMonthlyPayment(Contract contract) {
        BigDecimal carPrice = contract.getCar().getPrice();
        BigDecimal loanAmount = carPrice.subtract(contract.getInitialPayment());
        BigDecimal monthlyRate = contract.getAnnualRate()
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal pow = onePlusRate.pow(contract.getLeaseTermMonths());
        BigDecimal numerator = monthlyRate.multiply(pow);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE);
        return loanAmount
                .multiply(numerator)
                .divide(denominator, 2, RoundingMode.HALF_UP);
    }

    public ContractResponseDto closeContractById(Long id) {
        Contract contract = contractRepository.findById(id).orElseThrow();
        contract.setStatus(ContractStatus.CLOSED);
        Car car = contract.getCar();
        car.setStatus(CarStatus.AVAILABLE);
        carRepository.save(car);
        Contract saved = contractRepository.save(contract);
        contractFileRepository.save(saved);
        return contractMapper.mapToResponseDto(saved, calculateMonthlyPayment(saved));

    }

    public static String formatBigDecimal(String input) {
        return input.replaceAll(" ", "").replaceAll(",", ".");
    }
}
