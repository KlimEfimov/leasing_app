package ru.bell.hw3.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.hw3.entities.Car;
import ru.bell.hw3.entities.CarStatus;
import ru.bell.hw3.util.DBConnection;
import ru.bell.hw3.util.Queries;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarRepositoryTest {

    @Mock
    private Connection connection;

    @Mock
    private Statement statement;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private CarRepository carRepository;

    private Car testCar1, testCar2, testCar3;

    @BeforeEach
    void setUp() throws SQLException {
        try (MockedStatic<DBConnection> mocked = mockStatic(DBConnection.class)) {
            mocked.when(DBConnection::getConnection).thenReturn(connection);
        }
        testCar1 = new Car(
                "DTA21099765432101",
                "Toyota",
                "Camry",
                2020,
                new BigDecimal("25000.00"),
                CarStatus.AVAILABLE
        );
        testCar2 = new Car(
                "XTA21099765432101",
                "Lada",
                "Vesta",
                2021,
                new BigDecimal("100000.00"),
                CarStatus.LEASED
        );
        testCar3 = new Car(
                "WTA21099765432103",
                "Kia",
                "Rio",
                2005,
                new BigDecimal("200000.00"),
                CarStatus.AVAILABLE
        );
    }

    @Test
    void findAll_ShouldReturnAllCars() throws SQLException {
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery(Queries.CARS_FIND_ALL)).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, true, false);
        mockResultSetForCarList(List.of(testCar1, testCar2, testCar3));
        List<Car> cars = carRepository.findAll();
        assertEquals(3, cars.size());
        assertTrue(cars.containsAll(List.of(testCar1, testCar2, testCar3)));
        verify(statement).executeQuery(Queries.CARS_FIND_ALL);
    }

    @Test
    void findAll_ShouldHandleSQLException() throws SQLException {
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery(Queries.CARS_FIND_ALL)).thenThrow(new SQLException("DB error"));
        List<Car> cars = carRepository.findAll();
        assertTrue(cars.isEmpty());
    }

    @Test
    void findAllAvailable_ShouldReturnOnlyAvailableCars() throws SQLException {
        when(connection.createStatement()).thenReturn(statement);
        when(statement.executeQuery(Queries.CARS_FIND_ALL_AVAILABLE)).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        mockResultSetForCarList(List.of(testCar1, testCar3));
        List<Car> availableCars = carRepository.findAllAvailable();
        assertEquals(2, availableCars.size());
        assertTrue(availableCars.contains(testCar1));
        assertTrue(availableCars.contains(testCar3));
        assertFalse(availableCars.contains(testCar2));
        verify(statement).executeQuery(Queries.CARS_FIND_ALL_AVAILABLE);
    }

    @Test
    void findByVin_ShouldReturnMatchingCar() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false); // Одна запись
        mockResultSetForCar(testCar2);
        Optional<Car> foundCar = carRepository.findByVin(testCar2.getVin());
        assertTrue(foundCar.isPresent());
        assertEquals(testCar2, foundCar.get());
        verify(preparedStatement).setString(1, testCar2.getVin());
    }

    @Test
    void findByBrand_ShouldReturnMatchingCars() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        mockResultSetForCar(testCar1);
        List<Car> toyotaCars = carRepository.findByBrand("Toyota");
        assertEquals(1, toyotaCars.size());
        assertEquals(testCar1, toyotaCars.get(0));
        verify(preparedStatement).setString(1, "%Toyota%");
    }

    @Test
    void findByModel_ShouldReturnMatchingCars() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        mockResultSetForCarList(List.of(testCar1, testCar3));
        List<Car> carsWithModelContainingA = carRepository.findByModel("a");
        assertEquals(2, carsWithModelContainingA.size());
        assertTrue(carsWithModelContainingA.stream()
                .anyMatch(c -> c.getModel().equals("Camry")));
        assertTrue(carsWithModelContainingA.stream()
                .anyMatch(c -> c.getModel().equals("Rio")));
        verify(preparedStatement).setString(1, "%a%");
    }

    @Test
    void findByYear_ShouldReturnCarsForMatchingYear() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        mockResultSetForCar(testCar2);
        List<Car> cars2021 = carRepository.findByYear(2021);
        assertEquals(1, cars2021.size());
        assertEquals(testCar2, cars2021.get(0));
        verify(preparedStatement).setInt(1, 2021);
    }

    @Test
    void findByStatus_ShouldReturnCarsWithSpecificStatus() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        mockResultSetForCarList(List.of(testCar1, testCar3));
        List<Car> availableCars = carRepository.findByStatus(CarStatus.AVAILABLE);
        assertEquals(2, availableCars.size());
        assertTrue(availableCars.contains(testCar1));
        assertTrue(availableCars.contains(testCar3));
        verify(preparedStatement).setString(1, CarStatus.AVAILABLE.getDescription());
    }

    @Test
    void saveCar_ShouldPersistNewCar() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);
        carRepository.saveCar(testCar3);
        verify(preparedStatement).setString(1, testCar3.getVin());
        verify(preparedStatement).setString(2, testCar3.getBrand());
        verify(preparedStatement).setString(3, testCar3.getModel());
        verify(preparedStatement).setInt(4, testCar3.getYear());
        verify(preparedStatement).setBigDecimal(5, testCar3.getPrice());
        verify(preparedStatement).setString(6, testCar3.getStatus().getDescription());
        verify(preparedStatement).executeUpdate();
    }

    @Test
    void updateCar_ShouldModifyExistingCar() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);
        Car updatedCar = new Car(
                testCar1.getVin(),
                "Toyota",
                "Camry Hybrid",
                2021,
                new BigDecimal("30000.00"),
                CarStatus.LEASED
        );
        boolean isUpdated = carRepository.updateCar(updatedCar);
        assertTrue(isUpdated);
        verify(preparedStatement).setString(1, updatedCar.getBrand());
        verify(preparedStatement).setString(2, updatedCar.getModel());
        verify(preparedStatement).setInt(3, updatedCar.getYear());
        verify(preparedStatement).setBigDecimal(4, updatedCar.getPrice());
        verify(preparedStatement).setString(5, updatedCar.getStatus().getDescription());
        verify(preparedStatement).setString(6, updatedCar.getVin());
        verify(preparedStatement).executeUpdate();
    }

    @Test
    void isVinExist_ShouldReturnTrueForExistingVin() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        boolean exists = carRepository.isVinExist(testCar2.getVin());
        assertTrue(exists);
    }

    private void mockResultSetForCar(Car car) throws SQLException {
        when(resultSet.getString("vin")).thenReturn(car.getVin());
        when(resultSet.getString("brand")).thenReturn(car.getBrand());
        when(resultSet.getString("model")).thenReturn(car.getModel());
        when(resultSet.getInt("manufacture_year")).thenReturn(car.getYear());
        when(resultSet.getBigDecimal("price")).thenReturn(car.getPrice());
        when(resultSet.getString("status")).thenReturn(car.getStatus().getDescription());
    }

    private void mockResultSetForCarList(List<Car> cars) throws SQLException {
        when(resultSet.getString("vin")).thenReturn(cars.getFirst().getVin(),
                cars.stream().skip(1).map(Car::getVin).toArray(String[]::new));
        when(resultSet.getString("brand")).thenReturn(cars.getFirst().getBrand(),
                cars.stream().skip(1).map(Car::getBrand).toArray(String[]::new));
        when(resultSet.getString("model")).thenReturn(cars.getFirst().getModel(),
                cars.stream().skip(1).map(Car::getModel).toArray(String[]::new));
        when(resultSet.getInt("manufacture_year")).thenReturn(cars.getFirst().getYear(),
                cars.stream().skip(1).map(Car::getYear).toArray(Integer[]::new));
        when(resultSet.getBigDecimal("price")).thenReturn(cars.getFirst().getPrice(),
                cars.stream().skip(1).map(Car::getPrice).toArray(BigDecimal[]::new));
        when(resultSet.getString("status")).thenReturn(cars.getFirst().getStatus().getDescription(),
                cars.stream().skip(1).map(car -> car.getStatus().getDescription()).toArray(String[]::new));
    }
}