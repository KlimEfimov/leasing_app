package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.CarMapper;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.validation.car.CarCreateValidator;
import ru.bell.javaBellSchoolMay25.validation.car.CarSearchValidator;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;
    private final CarSearchValidator carSearchValidator;
    private final CarCreateValidator carCreateValidator;
    private final CarMapper carMapper;
    private final AmqpTemplate amqpTemplate;

    @Value("${spring.rabbitmq.template.exchange}")
    private final String exchangeName;
    @Value("${rabbitmq.routing-key.car}")
    private final String carRoutingKey;


    public List<CarResponseDto> getAll() {
        return carRepository.findAll().stream().map(carMapper::mapToResponseDto).toList();
    }

    public List<CarResponseDto> getAllAvailable() {
        return carRepository.findAllByStatus(CarStatus.AVAILABLE).stream().map(carMapper::mapToResponseDto).toList();
    }

    public List<CarResponseDto> search(String attribute, String value) {
        carSearchValidator.validateAttribute(attribute);
        carSearchValidator.validateValue(attribute, value);
        return switch (attribute.toLowerCase()) {
            case "vin" -> carRepository.findByVinContainingIgnoreCase(value).stream().map(carMapper::mapToResponseDto).toList();
            case "brand" -> carRepository.findByBrandContainingIgnoreCase(value).stream().map(carMapper::mapToResponseDto).toList();
            case "model" -> carRepository.findByModelContainingIgnoreCase(value).stream().map(carMapper::mapToResponseDto).toList();
            case "year" -> carRepository.findByYear(Integer.parseInt(value)).stream().map(carMapper::mapToResponseDto).toList();
            case "status" -> carRepository.findByStatus(CarStatus.valueOf(value.toUpperCase())).stream().map(carMapper::mapToResponseDto).toList();
            default -> throw new IllegalArgumentException("Unsupported search attribute: " + attribute);
        };
    }

    public void save(CarCreateDto carCreateDto) {
        Car car = carMapper.mapToEntity(carCreateDto);
        carCreateValidator.validateForCreate(car);
        amqpTemplate.convertAndSend(exchangeName, carRoutingKey, car);
    }

    public static String formatPrice(String price) {
        return price.replaceAll(" ", "").replaceAll(",", ".");
    }
}
