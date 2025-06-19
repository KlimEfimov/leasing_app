package ru.bell.javaBellSchoolMay25.mappers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.entities.ContractStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class ContractMapper {
    private final CarRepository carRepository;
    private final ClientRepository clientRepository;
    private final CarMapper carMapper;
    private final ClientMapper clientMapper;

    public Contract mapToEntity(ContractCreateDto dto) {
        Car car = carRepository.findByVin(dto.car().vin()).orElseThrow();
        Client client = clientRepository.findById(Long.parseLong(dto.client().id())).orElseThrow();
        Contract contract = new Contract();
        contract.setCar(car);
        contract.setClient(client);
        contract.setInitialPayment(new BigDecimal(dto.initialPayment()));
        contract.setAnnualRate(new BigDecimal(dto.annualRate()));
        contract.setLeaseTermMonths(Integer.parseInt(dto.leaseTermMonths()));
        return contract;
    }

    public Contract mapToEntity(ContractResponseDto dto) {
        Car car = carRepository.findByVin(dto.car().vin()).orElseThrow();
        Client client = clientRepository.findById(Long.parseLong(dto.client().id())).orElseThrow();
        Contract contract = new Contract();
        contract.setCar(car);
        contract.setClient(client);
        contract.setInitialPayment(new BigDecimal(dto.initialPayment()));
        contract.setAnnualRate(new BigDecimal(dto.annualRate()));
        contract.setLeaseTermMonths(Integer.parseInt(dto.leaseTermMonths()));
        contract.setContractNumber(Long.parseLong(dto.contractNumber()));
        contract.setStatus(dto.status().equals("Активен") ? ContractStatus.ACTIVE : ContractStatus.CLOSED);
        return contract;
    }

    public ContractResponseDto mapToResponseDto(Contract contract, BigDecimal monthlyPayment) {
        return new ContractResponseDto(
                String.valueOf(contract.getContractNumber()),
                carMapper.mapToResponseDto(contract.getCar()),
                clientMapper.mapToResponseDto(contract.getClient()),
                String.valueOf(contract.getInitialPayment()),
                String.valueOf(contract.getLeaseTermMonths()),
                String.valueOf(contract.getAnnualRate()),
                String.valueOf(monthlyPayment),
                contract.getStatus() == ContractStatus.ACTIVE ? "Активен" : "Закрыт"
        );
    }
}
