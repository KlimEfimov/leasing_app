package ru.bell.javaBellSchoolMay25.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.util.Queries;

import java.sql.ResultSet;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class CarRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<Car> findAll() {
        return jdbcTemplate.query(Queries.CARS_FIND_ALL, this::mapRow);
    }

    public List<Car> findAllAvailable() {
        return jdbcTemplate.query(Queries.CARS_FIND_ALL_AVAILABLE, this::mapRow);
    }

    public List<Car> findByVin(String vin) {
        return jdbcTemplate.query(Queries.CARS_FIND_BY_VIN,
                ps -> ps.setString(1, vin),
                this::mapRow);
    }

    public List<Car> findByBrand(String brand) {
        return jdbcTemplate.query(Queries.CARS_FIND_BY_BRAND,
                ps -> ps.setString(1, brand),
                this::mapRow);
    }

    public List<Car> findByModel(String model) {
        return jdbcTemplate.query(Queries.CARS_FIND_BY_MODEL,
                ps -> ps.setString(1, model),
                this::mapRow);
    }

    public List<Car> findByYear(int year) {
        return jdbcTemplate.query(Queries.CARS_FIND_BY_YEAR,
                ps -> ps.setInt(1, year),
                this::mapRow);
    }

    public List<Car> findByStatus(CarStatus status) {
        return jdbcTemplate.query(Queries.CARS_FIND_BY_STATUS,
                ps -> ps.setString(1, status.getDescription()),
                this::mapRow);
    }

    public Car saveCar(Car car) {
        jdbcTemplate.update(Queries.CARS_SAVE_CAR,
                car.getVin(),
                car.getBrand(),
                car.getModel(),
                car.getManufacture_year(),
                car.getPrice(),
                car.getStatus().getDescription());
        return car;
    }

    public Car updateCarStatus(String vin, CarStatus status) {
        int i = jdbcTemplate.update(Queries.CARS_UPDATE_CAR_STATUS, status.getDescription(), vin);
        if (i > 0) return findByVin(vin).getFirst();
        return new Car();

    }

    public boolean findVin(String vin) {
        Integer count = jdbcTemplate.queryForObject(Queries.FIND_VIN, Integer.class, vin);
        return count != null && count > 0;
    }

    private Car mapRow(ResultSet resultSet, int rowNumber) {
        try {
            return new Car(
                    resultSet.getString("vin"),
                    resultSet.getString("brand"),
                    resultSet.getString("model"),
                    resultSet.getInt("manufacture_year"),
                    resultSet.getBigDecimal("price"),
                    CarStatus.fromDescription(resultSet.getString("status"))
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
