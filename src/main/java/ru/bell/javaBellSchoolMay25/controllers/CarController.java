package ru.bell.javaBellSchoolMay25.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.ValidationResult;
import ru.bell.javaBellSchoolMay25.services.CarService;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping
    public ResponseEntity<List<CarResponseDto>> getAllCars() {
        return ResponseEntity.ok(carService.getAllCars());
    }

    @GetMapping("/available")
    public ResponseEntity<List<CarResponseDto>> getAllAvailableCars() {
        return ResponseEntity.ok(carService.getAllAvailableCars());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CarResponseDto>> searchCars(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {
        try {
            if (ClientController.isUrlEncoded(value)) value = URLDecoder.decode(value, StandardCharsets.UTF_8);
            if (!carService.isAttributeValid(attribute) || !carService.isValueValid(attribute, value)) return ResponseEntity.badRequest().build();
            return ResponseEntity.ok(carService.searchCars(attribute, value));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/reset")
    public void resetCar(@RequestHeader("Vin") String vin) {
        List<CarResponseDto> cars = carService.getAllCars();
        for (CarResponseDto car : cars) {
            carService.updateCarStatus(car.getVin(), CarStatus.AVAILABLE);
        }
    }

    @PostMapping
    public ResponseEntity<?> addCar(@RequestBody CarRequestDto carRequestDto) {
        ValidationResult validationResult = carService.validateCar(carRequestDto);
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest().body(validationResult.getErrors());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(carService.createCar(carRequestDto));
    }
}