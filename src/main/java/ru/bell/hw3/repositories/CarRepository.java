package ru.bell.hw3.repositories;

import ru.bell.hw3.entities.Car;
import ru.bell.hw3.entities.CarStatus;
import ru.bell.hw3.util.DBConnection;
import ru.bell.hw3.util.Queries;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarRepository {

//    private final Connection connection = DBConnection.getConnection();

    private final Connection connection;

    public CarRepository(Connection connection) {
        this.connection = connection;
    }

    public List<Car> findAll() {
        List<Car> cars = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(Queries.CARS_FIND_ALL)
        ) {
            while (resultSet.next()) cars.add(mapResultSetToEntity(resultSet));
        } catch (SQLException e) {
            System.err.println("Ошибка при загрузке cars: " + e.getMessage());
        }
        return cars;
    }

    public List<Car> findAllAvailable() {
        List<Car> cars = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(Queries.CARS_FIND_ALL_AVAILABLE)
        ) {
            while (resultSet.next()) cars.add(mapResultSetToEntity(resultSet));
        } catch (SQLException e) {
            System.err.println("Ошибка при загрузке cars: " + e.getMessage());
        }
        return cars;
    }

    public Optional<Car> findByVin(String vin) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_FIND_BY_VIN)) {
            statement.setString(1, vin);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToEntity(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Car> findByBrand(String brand) {
        List<Car> cars = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_FIND_BY_BRAND)) {
            statement.setString(1, "%" + brand + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) cars.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return cars;
    }

    public List<Car> findByModel(String model) {
        List<Car> cars = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_FIND_BY_MODEL)) {
            statement.setString(1, "%" + model + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) cars.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return cars;
    }

    public List<Car> findByYear(int year) {
        List<Car> cars = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_FIND_BY_YEAR)) {
            statement.setInt(1, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) cars.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return cars;
    }

    public List<Car> findByStatus(CarStatus status) {
        List<Car> cars = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_FIND_BY_STATUS)) {
            statement.setString(1, status.getDescription());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) cars.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return cars;
    }

    public void saveCar(Car car) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_SAVE_CAR)) {
            statement.setString(1, car.getVin());
            statement.setString(2, car.getBrand());
            statement.setString(3, car.getModel());
            statement.setInt(4, car.getYear());
            statement.setBigDecimal(5, car.getPrice());
            statement.setString(6, car.getStatus().getDescription());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean updateCar(Car car) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_UPDATE_CAR)) {
            statement.setString(1, car.getBrand());
            statement.setString(2, car.getModel());
            statement.setInt(3, car.getYear());
            statement.setBigDecimal(4, car.getPrice());
            statement.setString(5, car.getStatus().getDescription());
            statement.setString(6, car.getVin());

            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isVinExist(String vin) {
        try(PreparedStatement statement = connection.prepareStatement(Queries.FIND_VIN)) {
            statement.setString(1, vin);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Car mapResultSetToEntity(ResultSet resultSet) {
        try {
            return new Car(
                    resultSet.getString("vin"),
                    resultSet.getString("brand"),
                    resultSet.getString("model"),
                    resultSet.getInt("manufacture_year"),
                    resultSet.getBigDecimal("price"),
                    CarStatus.fromDescription(resultSet.getString("status"))
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}