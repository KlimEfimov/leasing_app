package ru.bell.hw3.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.hw3.LeasingConsoleApp;
import ru.bell.hw3.entities.Car;
import ru.bell.hw3.entities.CarStatus;
import ru.bell.hw3.repositories.CarRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private Scanner scanner;

    @InjectMocks
    private CarService carService;

    @Test
    void addCar_ShouldSaveCarWhenValidInput() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class)) {
            when(scanner.nextLine())
                    .thenReturn("XTA21099765432101")
                    .thenReturn("Toyota")
                    .thenReturn("Camry")
                    .thenReturn("2020")
                    .thenReturn("25000.00");
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(2020);
            when(carRepository.isVinExist(anyString())).thenReturn(false);
            carService.addCar();
            verify(carRepository).saveCar(any(Car.class));
            verify(carRepository).isVinExist("XTA21099765432101");
        }
    }

    @Test
    void listAllCars_ShouldPrintAllCars() {
        Car car1 = new Car("VIN1", "Toyota", "Camry", 2020, BigDecimal.valueOf(25000), CarStatus.AVAILABLE);
        Car car2 = new Car("VIN2", "BMW", "X5", 2021, BigDecimal.valueOf(60000), CarStatus.LEASED);
        when(carRepository.findAll()).thenReturn(List.of(car1, car2));
        carService.listAllCars();
        verify(carRepository).findAll();
    }

    @Test
    void requestVin_ShouldReturnValidVin() {
        when(scanner.nextLine())
                .thenReturn("invalid")
                .thenReturn("XTA21099765432101");
        when(carRepository.isVinExist(anyString()))
                .thenReturn(false);
        String vin = carService.requestVin();
        assertEquals("XTA21099765432101", vin);
    }

    @Test
    void requestVin_ShouldCheckVinUniqueness() {
        when(scanner.nextLine())
                .thenReturn("XTA21099765432101")
                .thenReturn("XTA99999999999999");
        when(carRepository.isVinExist("XTA21099765432101")).thenReturn(true);
        when(carRepository.isVinExist("XTA99999999999999")).thenReturn(false);
        String vin = carService.requestVin();
        assertEquals("XTA99999999999999", vin);
    }

    @Test
    void requestBrand_ShouldReturnBrand() {
        when(scanner.nextLine()).thenReturn("Toyota");
        String brand = carService.requestBrand();
        assertEquals("Toyota", brand);
    }

    @Test
    void requestModel_ShouldReturnModel() {
        when(scanner.nextLine()).thenReturn("Camry");
        String model = carService.requestModel();
        assertEquals("Camry", model);
    }

    @Test
    void requestYear_ShouldReturnValidYear() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class)) {
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(1899);
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(3000);
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(2020);
            int year = carService.requestYear();
            assertEquals(2020, year);
        }
    }

    @Test
    void requestPrice_ShouldReturnValidPrice() {
        when(scanner.nextLine())
                .thenReturn("invalid")
                .thenReturn("-100")
                .thenReturn("25000.50");
        BigDecimal price = carService.requestPrice();
        assertEquals(new BigDecimal("25000.50"), price);
    }

    @Test
    void isYearCorrect_ShouldValidateYear() {
        assertTrue(CarService.isYearCorrect(2000));
        assertTrue(CarService.isYearCorrect(2023));
        assertFalse(CarService.isYearCorrect(1899));
        assertFalse(CarService.isYearCorrect(3000));
    }
}