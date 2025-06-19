package ru.bell.javaBellSchoolMay25.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;

import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<Car, String> {
    List<Car> findAllByStatus(CarStatus status);

    List<Car> findByVinContainingIgnoreCase(String value);

    List<Car> findByBrandContainingIgnoreCase(String value);

    List<Car> findByModelContainingIgnoreCase(String value);

    List<Car> findByYear(int i);

    List<Car> findByStatus(CarStatus carStatus);

    boolean existsByVin(String vin);

    Optional<Car> findByVin(String vin);
}
