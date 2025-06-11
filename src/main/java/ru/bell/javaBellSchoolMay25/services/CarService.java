package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.ValidationResult;
import ru.bell.javaBellSchoolMay25.mappers.CarMapper;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final CarMapper carMapper;

    public List<CarResponseDto> getAllCars() {
        return carRepository.findAll().stream()
                .map(carMapper::carToCarResponseDto)
                .collect(Collectors.toList());
    }

    public List<CarResponseDto> getAllAvailableCars() {
        return carRepository.findAllAvailable().stream()
                .map(carMapper::carToCarResponseDto)
                .collect(Collectors.toList());
    }

    public boolean isAttributeValid(String attribute) {
        return List.of("vin", "brand", "model", "manufacture_year", "status").contains(attribute);
    }

    public boolean isValueValid(String attribute, String value) {
        switch (attribute) {
            case "vin" -> {
                return isVinValid(value);
            }
            case "brand" -> {
                return isBrandValid(value);
            }
            case "model" -> {
                return isModelValid(value);
            }
            case "manufacture_year" -> {
                return isYearValid(value);
            }
            case "price" -> {
                return isPriceValid(value);
            }
            case "status" -> {
                return isStatusValid(value);
            }
            default -> {
                return false;
            }
        }
    }

    public List<CarResponseDto> searchCars(String attribute, String value) {
        switch (attribute) {
            case "vin" -> {
                return carRepository.findByVin(value).stream().map(carMapper::carToCarResponseDto).collect(Collectors.toList());
            }
            case "brand" -> {
                return carRepository.findByBrand(value).stream().map(carMapper::carToCarResponseDto).collect(Collectors.toList());
            }
            case "model" -> {
                return carRepository.findByModel(value).stream().map(carMapper::carToCarResponseDto).collect(Collectors.toList());
            }
            case "manufacture_year" -> {
                return carRepository.findByYear(castYear(value)).stream().map(carMapper::carToCarResponseDto).collect(Collectors.toList());
            }
            case "status" -> {
                return carRepository.findByStatus(castStatus(value)).stream().map(carMapper::carToCarResponseDto).collect(Collectors.toList());
            }
            default -> {
                return List.of();
            }
        }
    }

    public boolean isVinValid(String vin) {
        return vin.matches(Constants.VIN_REGEX);
    }

    private boolean isBrandValid(String brand) {
        return true;
    }

    private boolean isModelValid(String model) {
        return true;
    }

    private int castYear(String year) {
        if (year.matches(Constants.POSITIVE_INT)) return Integer.parseInt(year);
        return -1;
    }

    public boolean isYearValid(String year) {
        int manufactureYear = castYear(year);
        return manufactureYear >= Constants.MIN_MANUFACTURING_YEAR && manufactureYear <= Constants.MAX_MANUFACTURING_YEAR;
    }

    private BigDecimal castPrice(String price) {
        if (price
                .replaceAll(",", ".")
                .replaceAll(" ", "")
                .matches(Constants.POSITIVE_BIGDECIMAL)) return new BigDecimal(price);
        return new BigDecimal(-1);
    }

    public boolean isPriceValid(String price) {
        BigDecimal castedPrice = castPrice(price);
        return castedPrice.compareTo(BigDecimal.ZERO) > 0;
    }

    private CarStatus castStatus(String status) {
        CarStatus carStatus = null;
        if (status.equals("Доступен")) carStatus = CarStatus.AVAILABLE;
        if (status.equals("В лизинге")) carStatus = CarStatus.LEASED;
        return carStatus;
    }

    private boolean isStatusValid(String status) {
        return castStatus(status) != null;
    }

    private boolean isVinUnique(String vin) {
        return !carRepository.findVin(vin);
    }

    public ValidationResult validateCar(CarRequestDto carRequestDto) {
        ValidationResult result = new ValidationResult();
        if (!isVinValid(carRequestDto.getVin())) result.addError("vin", "Некорректный VIN.");
        if (!isVinUnique(carRequestDto.getVin())) result.addError("vin", "Автомобиль с таким VIN уже сохранен в БД.");
        if (!isYearValid(carRequestDto.getManufacture_year())) result.addError("manufacture_year", "Некорректный год выпуска.");
        if (!isPriceValid(carRequestDto.getPrice())) result.addError("price", "Некорректная цена.");
        return result;
    }

    public CarResponseDto createCar(CarRequestDto carRequestDto) {
        Car car = carMapper.carRequestDtoToCar(carRequestDto);
        car.setStatus(CarStatus.AVAILABLE);
        return carMapper.carToCarResponseDto(carRepository.saveCar(car));
    }

    public boolean isCarRequestDtoEqualCar(CarRequestDto dto, CarResponseDto control) {
        boolean isEqual = true;
        if (!dto.getBrand().equals(control.getBrand())) isEqual = false;
        if (!dto.getModel().equals(control.getModel())) isEqual = false;
        if (!dto.getManufacture_year().equals(String.valueOf(control.getManufacture_year()))) isEqual = false;
        if (!dto.getPrice().equals(String.valueOf(control.getPrice()))) isEqual = false;
        return isEqual;
    }

    public Car updateCarStatus(String vin, CarStatus carStatus) {
        return carRepository.updateCarStatus(vin, carStatus);
    }
}
