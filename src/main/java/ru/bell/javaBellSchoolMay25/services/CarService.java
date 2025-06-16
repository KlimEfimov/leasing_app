package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public List<Car> getAllAvailableCars() {
        return carRepository.findAllByStatus(CarStatus.AVAILABLE);
    }







    public static String formatPrice(String price) {
        return price.replaceAll(" ", "").replaceAll(",", ".");
    }


}
