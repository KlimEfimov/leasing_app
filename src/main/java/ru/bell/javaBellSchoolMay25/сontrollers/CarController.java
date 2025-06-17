package ru.bell.javaBellSchoolMay25.сontrollers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.dto.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.CarResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.CarMapper;
import ru.bell.javaBellSchoolMay25.services.CarService;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;
//    private final CarMapper carMapper;

    @PostMapping
    public ResponseEntity<CarResponseDto> create(@RequestBody @Valid CarCreateDto carCreateDto) {
        CarResponseDto savedCar = carService.save(carCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCar);
    }

    @GetMapping
    public ResponseEntity<List<CarResponseDto>> findAll() {
        return ResponseEntity.ok(carService.getAll());
    }

    @GetMapping("/available")
    public ResponseEntity<List<CarResponseDto>> findAllAvailable() {
        return ResponseEntity.ok(carService.getAllAvailable());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CarResponseDto>> searchByAttribute(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {
        List<CarResponseDto> cars = carService.search(attribute, value);
        return ResponseEntity.ok(cars);
    }
}
