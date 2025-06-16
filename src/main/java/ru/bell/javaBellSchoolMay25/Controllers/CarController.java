package ru.bell.javaBellSchoolMay25.Controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.services.CarService;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

//    private final CarRepository carRepository;

    @PostMapping
    public ResponseEntity<String> createCar(@RequestBody @Valid Car car) {
        // Сюда попадаем только если валидация успешна
        return ResponseEntity.ok("Car with VIN " + car.getVin() + " is valid!");
    }


    @GetMapping
    public ResponseEntity<List<Car>> findAllCars() {
        return ResponseEntity.ok(carService.getAllCars());
    }

    @GetMapping("/available")
    public ResponseEntity<List<Car>> findAllAvailableCars() {
        return ResponseEntity.ok(carService.getAllAvailableCars());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Car>> searchCarsByAttribute(
            @RequestHeader("X-Search-Attribute") String attribute,
            @RequestHeader("X-Search-Value") String value) {

        List<Car> cars = carService.searchCars(attribute, value);
        return ResponseEntity.ok(cars);
    }




}
