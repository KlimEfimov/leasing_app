package ru.bell.hw3.menus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.bell.hw3.LeasingConsoleApp;
import ru.bell.hw3.entities.Car;
import ru.bell.hw3.entities.CarStatus;
import ru.bell.hw3.services.CarSearchService;
import ru.bell.hw3.services.CarService;
import ru.bell.hw3.util.DBInitializer;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarMenuTest {

    @Mock
    private CarService carService;

    @Mock
    private CarSearchService carSearchService;

    @InjectMocks
    private CarMenu carMenu;

    @Test
    void showCarMenu_ShouldCallAddCarWhenChoiceIs1() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class);
            MockedStatic<DBInitializer> dbInitializerMockedStatic = mockStatic(DBInitializer.class)
        ) {
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(1, 0);
            when(DBInitializer.isDBInitialized()).thenReturn(true);
            carMenu.showCarMenu();
            verify(carService).addCar();
        }
    }

    @Test
    void showCarMenu_ShouldCallListAllCarsWhenChoiceIs2() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class);
            MockedStatic<DBInitializer> dbInitializerMockedStatic = mockStatic(DBInitializer.class)
        ) {
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(2, 0);
            when(DBInitializer.isDBInitialized()).thenReturn(true);
            carMenu.showCarMenu();
            verify(carService).listAllCars();
        }
    }

    @Test
    void showCarMenu_ShouldExitWhenChoiceIs0() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class);
            MockedStatic<DBInitializer> dbInitializerMockedStatic = mockStatic(DBInitializer.class)
        ) {
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(0);
            when(DBInitializer.isDBInitialized()).thenReturn(true);
            carMenu.showCarMenu();
            verify(carService, never()).addCar();
            verify(carService, never()).listAllCars();
        }
    }

    @Test
    void showCarSearchMenu_ShouldSearchByVinWhenChoiceIs1() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class);
            MockedStatic<DBInitializer> dbInitializerMockedStatic = mockStatic(DBInitializer.class)
        ) {
            Car testCar = new Car("VIN123", "Toyota", "Camry", 2020,
                    new BigDecimal("25000"), CarStatus.AVAILABLE);
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(1, 0);
            when(DBInitializer.isDBInitialized()).thenReturn(true);
            when(carSearchService.searchByVin()).thenReturn(testCar);
            carMenu.showCarSearchMenu();
            verify(carSearchService).searchByVin();
        }
    }

    @Test
    void showCarSearchMenu_ShouldSearchByBrandWhenChoiceIs2() {
        try(MockedStatic<LeasingConsoleApp> mockedStatic = mockStatic(LeasingConsoleApp.class);
            MockedStatic<DBInitializer> dbInitializerMockedStatic = mockStatic(DBInitializer.class)
        ) {
            List<Car> testCars = List.of(
                    new Car("VIN1", "Toyota", "Camry", 2020, new BigDecimal("25000"), CarStatus.AVAILABLE),
                    new Car("VIN2", "Toyota", "Corolla", 2021, new BigDecimal("30000"), CarStatus.AVAILABLE)
            );
            mockedStatic.when(LeasingConsoleApp::readUserChoice).thenReturn(2, 0);
            when(DBInitializer.isDBInitialized()).thenReturn(true);
            when(carSearchService.searchByBrand()).thenReturn(testCars);
            carMenu.showCarSearchMenu();
            verify(carSearchService).searchByBrand();
        }
    }
}