package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.ContractMapper;
import ru.bell.javaBellSchoolMay25.repositories.ContractRepository;
import ru.bell.javaBellSchoolMay25.repositories.PaymentRepository;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final CarService carService;
    private final ClientService clientService;
    private final PaymentService paymentService;
    private final ContractMapper contractMapper;
    private final ContractRepository contractRepository;
    private final PaymentRepository paymentRepository;

    public ValidationResult validateContract(ContractRequestDto contractRequestDto) {
        ValidationResult result = new ValidationResult();
        CarRequestDto carRequestDto = contractRequestDto.getCar();
        Client client = contractRequestDto.getClient();
        if (!carService.isVinValid(carRequestDto.getVin())) {
            result.addError("vin", "Некорректный VIN.");
            return result;
        }
        if (!clientService.isPassportValid(client.getPassport_number())) {
            result.addError("passport", "Некорректный паспорт.");
            return result;
        }
        CarResponseDto controlCar = carService.searchCars("vin", carRequestDto.getVin()).getFirst();
        if (!carService.isYearValid(carRequestDto.getManufacture_year())) result.addError("year", "Некорректный год выпуска.");
        if (!carService.isPriceValid(carRequestDto.getPrice())) result.addError("price", "Некорректная цена.");
        if (controlCar.getStatus().equals("В лизинге")) result.addError("car", "Данный автомобиль уже в лизинге.");
        if (!carService.isCarRequestDtoEqualCar(carRequestDto, controlCar))
            result.addError("car", "Для автомобиля с VIN " + carRequestDto.getVin() + " указаны неверные данные.");
        if (carService.searchCars("vin", carRequestDto.getVin()).isEmpty())
            result.addError("car", "Автомобиль с VIN " + carRequestDto.getVin() + " не найден.");
        if (!clientService.isPassportValid(client.getPassport_number())) {
            result.addError("passport", "Некорректный паспорт.");
            return result;
        }
        ClientResponseDto controlClient = clientService.searchClients("passport_number", client.getPassport_number()).getFirst();
        if (!clientService.isPhoneValid(client.getPhone())) result.addError("phone", "Некорректный номер телефона.");
        if (!clientService.isClientEqualClientResponseDto(client, controlClient))
            result.addError("client", "Для клиента с паспортом " + client.getPassport_number() + " указаны неверные данные.");
        if (clientService.searchClients("passport_number", client.getPassport_number()).isEmpty()
                || clientService.searchClients("phone", client.getPhone()).isEmpty())
            result.addError("client", "Клиента с указанными данными не найден.");
        if (!isLeaseTermValid(contractRequestDto.getLeaseTerm())) result.addError("leaseTerm", "Некорректный срок аренды.");
        if (!isInitialPaymentValid(contractRequestDto.getInitialPayment(), contractRequestDto.getCar().getPrice()))
            result.addError("initialPayment", "Некорректный первоначальный платеж.");
        if (!isAnnualRateValid(contractRequestDto.getAnnualRate())) result.addError("annualRate", "Некорректная ставка.");
        return result;
    }

    public ContractResponseDto createContract(ContractRequestDto contractRequestDto) {
        LeasingContract contract = contractMapper.contractRequestDtoToContract(contractRequestDto);
        contract.setId(findLastContract() + 1);
        contract.setStatus(ContractStatus.ACTIVE);
        Car fromRepo = carService.updateCarStatus(contract.getCar().getVin(), CarStatus.LEASED);
        contract.setCar(fromRepo);
        LeasingContract resultContract = contractRepository.saveContract(contract);
        ContractResponseDto contractResponseDto = contractMapper.contractToContractResponseDto(resultContract);
        contractResponseDto.setMonthlyPayment(String.valueOf(paymentService.generatePayments(contract).getFirst().getAmount()));
        return contractResponseDto;
    }

    public List<ContractResponseDto> getActiveContracts() {
        List<ContractResponseDto> activeContractsDtos = new ArrayList<>();
        List<LeasingContract> activeContracts = contractRepository.findActiveContracts();
        for (LeasingContract activeContract : activeContracts) {
            ContractResponseDto contractResponseDto = contractMapper.contractToContractResponseDto(activeContract);
            Payment monthlyPayment = paymentRepository.findAllByContractID(generateFileName(activeContract.getId())).getFirst();
            contractResponseDto.setMonthlyPayment(String.valueOf(monthlyPayment.getAmount()));
            activeContractsDtos.add(contractResponseDto);
        }
        return activeContractsDtos;
    }

    public List<ContractResponseDto> getContractsByClientId(String clientId) {
        List<ContractResponseDto> contractResponseDtos = new ArrayList<>();
        if (!clientId.matches(Constants.POSITIVE_INT)) return List.of();
        List<LeasingContract> clientContracts = contractRepository.findContractsByClientId(Long.parseLong(clientId));
        for (LeasingContract clientContract : clientContracts) {
            ContractResponseDto contractResponseDto = contractMapper.contractToContractResponseDto(clientContract);
            Payment monthlyPayment = paymentRepository.findAllByContractID(generateFileName(clientContract.getId())).getFirst();
            contractResponseDto.setMonthlyPayment(String.valueOf(monthlyPayment.getAmount()));
            contractResponseDtos.add(contractResponseDto);
        }
        return contractResponseDtos;
    }

    public ContractResponseDto closeContractById(String contractId) {
        if (!contractId.matches(Constants.POSITIVE_INT)) return new ContractResponseDto();
        LeasingContract contract = contractRepository.closeContractById(contractId);
        carService.updateCarStatus(contract.getCar().getVin(), CarStatus.AVAILABLE);
        if (contract == null) return new ContractResponseDto();
        ContractResponseDto contractResponseDto = contractMapper.contractToContractResponseDto(contract);
        Payment monthlyPayment = paymentRepository.findAllByContractID(generateFileName(contract.getId())).getFirst();
        contractResponseDto.setMonthlyPayment(String.valueOf(monthlyPayment.getAmount()));
        return contractResponseDto;
    }

    private boolean isLeaseTermValid(String leaseTerm) {
        int numLeaseTerm = castLeaseTerm(leaseTerm);
        return numLeaseTerm > Constants.MIN_LEASE_TERM && numLeaseTerm < Constants.MAX_LEASE_TERM;
    }

    private int castLeaseTerm(String leaseTerm) {
        if (leaseTerm.matches(Constants.POSITIVE_INT)) return Integer.parseInt(leaseTerm);
        return -1;
    }

    private boolean isInitialPaymentValid(String initialPayment, String carPrice) {
        BigDecimal bdInitialPayment = castBigDecimal(initialPayment);
        BigDecimal bdCarPrice = castBigDecimal(carPrice);
        if (bdInitialPayment.compareTo(bdCarPrice) >= 0) return false;
        if (bdInitialPayment.compareTo(bdCarPrice.multiply(Constants.MIN_INITIAL_PAYMENT)) < 0) return false;
        return true;
    }

    private BigDecimal castBigDecimal(String input) {
        String formatInput = formatBDInput(input);
        if (formatInput.matches(Constants.POSITIVE_BIGDECIMAL)) return new BigDecimal(formatInput);
        return new BigDecimal(-1);
    }

    private boolean isAnnualRateValid(String annualRate) {
        BigDecimal bdAnnualRate = castBigDecimal(annualRate);
        return !bdAnnualRate.equals(BigDecimal.ZERO) && bdAnnualRate.compareTo(BigDecimal.valueOf(Constants.MAX_ANNUAL_RATE)) <= 0;
    }

    public static String formatBDInput(String input) {
        return input.replaceAll("\\s", "")
                .replaceAll(",", ".");
    }

    private long findLastContract() {
        List<String> contractsNames = contractRepository.loadContractsNames();
        if (contractsNames == null || contractsNames.isEmpty()) return 0;
        else {
            String lastContractName = contractsNames.getLast().replaceAll(".json", "");
            while (lastContractName.charAt(0) == '0') lastContractName = lastContractName.substring(1);
            return Long.parseLong(lastContractName);
        }
    }

    public static String generateFileName(long contractId) {
        StringBuilder sb = new StringBuilder(contractId + "");
        while (sb.length() < 5) sb.insert(0, "0");
        return sb.toString();
    }
}
