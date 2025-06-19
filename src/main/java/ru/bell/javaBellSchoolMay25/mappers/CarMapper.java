package ru.bell.javaBellSchoolMay25.mappers;

import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.services.CarService;

import java.math.BigDecimal;

@Component
public class CarMapper {

    public Car mapToEntity(CarCreateDto dto) {
        return new Car(
                dto.vin(),
                dto.brand(),
                dto.model(),
                Integer.parseInt(dto.year()),
                new BigDecimal(CarService.formatPrice(dto.price())),
                CarStatus.AVAILABLE
        );
    }

    public CarResponseDto mapToResponseDto(Car car) {
        return new CarResponseDto(
                car.getVin(),
                car.getBrand(),
                car.getModel(),
                String.valueOf(car.getYear()),
                String.valueOf(car.getPrice()),
                car.getStatus() == CarStatus.AVAILABLE ? "Доступен" : "В лизинге"
        );
    }
}
