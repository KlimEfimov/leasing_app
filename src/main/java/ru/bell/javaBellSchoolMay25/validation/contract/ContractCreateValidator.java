package ru.bell.javaBellSchoolMay25.validation.contract;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ClientForContractDto;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractCreateDto;
import ru.bell.javaBellSchoolMay25.exceptions.InconsistentDataException;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;
import ru.bell.javaBellSchoolMay25.services.CarService;
import ru.bell.javaBellSchoolMay25.services.ClientService;
import ru.bell.javaBellSchoolMay25.services.ContractService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class ContractCreateValidator {

    private final CarRepository carRepository;
    private final ClientRepository clientRepository;

    public void validateForCreate(ContractCreateDto contractCreateDto) {
        CarCreateDto carCreateDto = contractCreateDto.car();
        Car car = carRepository.findByVin(carCreateDto.vin()).orElseThrow();
        if (car.getStatus() == CarStatus.LEASED) throw new IllegalStateException("Car with vin " + car.getVin() + " is already leased.");
        if (!dtoEqualsCar(carCreateDto, car)) throw new InconsistentDataException("Inconsistent data for car with vin: " + carCreateDto.vin());
        try {
            Long.parseLong(contractCreateDto.client().id());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Client id must be a number");
        }
        ClientForContractDto clientDto = contractCreateDto.client();
        Client controlClient = clientRepository.findById(Long.parseLong(clientDto.id())).orElseThrow();
        if (!dtoEqualsClient(clientDto, controlClient)) throw new InconsistentDataException("Inconsistent data for client with id: " + clientDto.id());

        String formattedInitialPayment = ContractService.formatBigDecimal(contractCreateDto.initialPayment());
        if (!isPositiveBigDecimal(formattedInitialPayment)) throw new IllegalArgumentException("Initial payment must be a number");
        validateInitialPayment(formattedInitialPayment, car.getPrice());

        String formattedAnnualRate = ContractService.formatBigDecimal(contractCreateDto.annualRate());
        if (!isPositiveBigDecimal(formattedAnnualRate)) throw new IllegalArgumentException("Annual rate must be a number");
        validateAnnualRate(formattedAnnualRate);

        if (!isPositiveInt(contractCreateDto.leaseTermMonths())) throw new IllegalArgumentException("Lease term must be a number");
        validateLeaseTermMonths(contractCreateDto.leaseTermMonths());
    }

    private boolean dtoEqualsCar(CarCreateDto carCreateDto, Car car) {
        if (!carCreateDto.vin().equals(car.getVin())) return false;
        if (!carCreateDto.brand().equals(car.getBrand())) return false;
        if (!carCreateDto.model().equals(car.getModel())) return false;
        if (!carCreateDto.year().equals(String.valueOf(car.getYear()))) return false;
        if (!CarService.formatPrice(carCreateDto.price()).equals(String.valueOf(car.getPrice()))) return false;
        return true;
    }

    private boolean dtoEqualsClient(ClientForContractDto dto, Client client) {
        if (Long.parseLong(dto.id()) != client.getId()) return false;
        if (!dto.fullName().equals(client.getFullName())) return false;
        if (!ClientService.formatPassport(dto.passportNumber()).equals(client.getPassportNumber())) return false;
        if (!ClientService.formatPhone(dto.phone()).equals(client.getPhone())) return false;
        return true;
    }

    private boolean isPositiveInt(String str) {
        return str.matches(Constants.POSITIVE_INT);
    }

    private boolean isPositiveBigDecimal(String str) {
        return str.matches(Constants.POSITIVE_BIGDECIMAL);
    }

    private void validateInitialPayment(String initialPayment, BigDecimal carPrice) {
        BigDecimal numericInitialPayment = new BigDecimal(initialPayment);
        if (numericInitialPayment.compareTo(carPrice) >= 0) throw new InconsistentDataException("Initial payment can not be equal or greater than car price");
        if (numericInitialPayment.compareTo(carPrice.multiply(Constants.MIN_INITIAL_PAYMENT)) < 0) {
            String message = String.format("Initial payment can not be less than %d%% of car price.", Constants.MIN_INITIAL_PAYMENT.multiply(BigDecimal.valueOf(100)).intValue());
            throw new InconsistentDataException(message);
        }
    }

    private void validateAnnualRate(String annualRate) {
        BigDecimal numericAnnualRate = new BigDecimal(annualRate);
        if (numericAnnualRate.equals(BigDecimal.ZERO) || numericAnnualRate.compareTo(BigDecimal.valueOf(Constants.MAX_ANNUAL_RATE)) > 0) {
            String message = "Annual rate should be bigger then 0% and less then " + Constants.MAX_ANNUAL_RATE + "%.";
            throw new InconsistentDataException(message);
        }
    }

    private void validateLeaseTermMonths(String leaseTermMonths) {
        int months = Integer.parseInt(leaseTermMonths);
        if (months < Constants.MIN_LEASE_TERM || months > Constants.MAX_LEASE_TERM) {
            String message = "Lease term should be bigger then " + Constants.MIN_LEASE_TERM + " and less then " + Constants.MAX_LEASE_TERM + " months.";
            throw new InconsistentDataException(message);
        }
    }

}
