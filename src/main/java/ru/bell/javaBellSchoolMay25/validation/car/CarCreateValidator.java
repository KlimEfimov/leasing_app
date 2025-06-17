package ru.bell.javaBellSchoolMay25.validation.car;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.dto.CarCreateDto;
import ru.bell.javaBellSchoolMay25.exceptions.DuplicateVinException;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;

@Component
@RequiredArgsConstructor
public class CarCreateValidator {

    private final CarRepository carRepository;

//    public void validateForCreate(CarCreateDto carDto) {
//        if (carRepository.existsByVin(carDto.vin())) {
//            throw new DuplicateVinException(carDto.vin());
//        }
//    }

    public void validateForCreate(Car car) {
        if (carRepository.existsByVin(car.getVin())) {
            throw new DuplicateVinException(car.getVin());
        }
    }
}
