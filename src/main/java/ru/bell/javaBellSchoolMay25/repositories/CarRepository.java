package ru.bell.javaBellSchoolMay25.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, String> {
    List<Car> findAllByStatus(CarStatus status);
}
