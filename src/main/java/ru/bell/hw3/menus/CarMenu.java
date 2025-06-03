package ru.bell.hw3.menus;

import ru.bell.hw3.LeasingConsoleApp;
import ru.bell.hw3.entities.Car;
import ru.bell.hw3.repositories.CarRepository;
import ru.bell.hw3.services.CarSearchService;
import ru.bell.hw3.services.CarService;
import ru.bell.hw3.util.DBConnection;
import ru.bell.hw3.util.DBInitializer;

import java.util.List;
import java.util.Scanner;

public class CarMenu {

    private final CarService carService;
    private final CarSearchService carSearchService;


    public CarMenu(CarService carService, CarSearchService carSearchService) {
        this.carService = carService;
        this.carSearchService = carSearchService;
    }

    public void showCarMenu() {
        while (true) {
            System.out.println("\nУправление автомобилями");
            System.out.println("1. Добавить автомобиль");
            System.out.println("2. Список всех автомобилей");
            System.out.println("3. Поиск по критериям");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice();
            if (!DBInitializer.isDBInitialized()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }

            switch (choice) {
                case 1 -> carService.addCar();
                case 2 -> carService.listAllCars();
                case 3 -> showCarSearchMenu();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public void showCarSearchMenu() {
        while (true) {
            System.out.println("\nПоиск автомобилей");
            System.out.println("1. Поиск по VIN");
            System.out.println("2. Поиск по марке");
            System.out.println("3. Поиск по модели");
            System.out.println("4. Поиск по году выпуска");
            System.out.println("5. Поиск по статусу");
            System.out.println("0. Назад");
            System.out.print("Выберите критерий поиска: ");
            int choice = LeasingConsoleApp.readUserChoice();
            if (!DBInitializer.isDBInitialized()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }
            switch (choice) {
                case 1 -> {
                    Car car = carSearchService.searchByVin();
                    if (car == null) System.out.println("Автомобиль с указанным VIN не найден.");
                    else System.out.println(car);
                }
                case 2 -> printSearchResults(carSearchService.searchByBrand());
                case 3 -> printSearchResults(carSearchService.searchByModel());
                case 4 -> printSearchResults(carSearchService.searchByYear());
                case 5 -> printSearchResults(carSearchService.searchByStatus());
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }



    private void printSearchResults(List<Car> result) {
        if (result.isEmpty()) System.out.println("Автомобили с указанными параметрами не найдены.");
        else for (Car car : result) System.out.println(car);
    }
}