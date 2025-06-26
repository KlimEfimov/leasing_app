package ru.bell.javaBellSchoolMay25.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.services.CarService;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CarResponseDto> create(@RequestBody @Valid CarCreateDto carCreateDto) {
        CarResponseDto savedCar = carService.save(carCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCar);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CarResponseDto>> findAll() {
        return ResponseEntity.ok(carService.getAll());
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<CarResponseDto>> findAllAvailable() {
        return ResponseEntity.ok(carService.getAllAvailable());
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<CarResponseDto>> searchByAttribute(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {
        List<CarResponseDto> cars = carService.search(attribute, value);
        return ResponseEntity.ok(cars);
    }
}
