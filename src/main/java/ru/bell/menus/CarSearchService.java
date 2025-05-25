package ru.bell.menus;

import ru.bell.LeasingConsoleApp;
import ru.bell.entities.Car;
import ru.bell.entities.CarStatus;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class CarSearchService {

    private final List<Car> cars;
    private final Scanner scanner;
    private final CarMenu carMenu;

    public CarSearchService(List<Car> cars, Scanner scanner, CarMenu menu) {
        this.cars = cars;
        this.scanner = scanner;
        this.carMenu = menu;
    }

    public void showSearchMenu() {
        while (true) {
            System.out.println("\nПоиск автомобилей");
            System.out.println("1. Поиск по VIN");
            System.out.println("2. Поиск по марке");
            System.out.println("3. Поиск по модели");
            System.out.println("4. Поиск по году выпуска");
            System.out.println("5. Поиск по статусу");
            System.out.println("0. Назад");
            System.out.print("Выберите критерий поиска: ");

            int choice = LeasingConsoleApp.readUserChoice(scanner);

            switch (choice) {
                case 1 -> printSearchResults(searchByVin(requestVin()));
                case 2 -> printSearchResults(searchByBrand(carMenu.setBrand()));
                case 3 -> printSearchResults(searchByModel(carMenu.setModel()));
                case 4 -> printSearchResults(searchByYear(carMenu.setYear()));
                case 5 -> printSearchResults(searchByStatus(requestStatus()));
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public List<Car> searchByVin(String vin) {
        return cars.stream()
                .filter(car -> car.getVin().toLowerCase().contains(vin))
                .collect(Collectors.toList());
    }

    private String requestVin() {
        System.out.print("Введите VIN или часть VIN: ");
        return scanner.nextLine().trim().toLowerCase();
    }

    public List<Car> searchByBrand(String brand) {
        return cars.stream()
                .filter(car -> car.getBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    public List<Car> searchByModel(String model) {
        return cars.stream()
                .filter(car -> car.getModel().equalsIgnoreCase(model))
                .collect(Collectors.toList());
    }

    public List<Car> searchByYear(int year) {
        return cars.stream()
                .filter(car -> car.getYear() == year)
                .collect(Collectors.toList());
    }

    public List<Car> searchByStatus(CarStatus status) {
        return cars.stream()
                .filter(car -> car.getStatus() == status)
                .collect(Collectors.toList());
    }

    private CarStatus requestStatus() {
        System.out.println("Доступные статусы:");
        for (int i = 0; i < CarStatus.values().length; i++) {
            System.out.println((i + 1) + ". " + CarStatus.values()[i]);
        }
        int choice = -1;
        String aux;
        while (choice == -1) {
            System.out.print("Выберите статус: ");
            aux = scanner.nextLine().trim().toLowerCase();
            if (!aux.matches("\\d+")) System.out.println("Ошибка: введите число");
            else {
                choice = Integer.parseInt(aux);
                if (choice <= 0 || choice > CarStatus.values().length) {
                    choice = -1;
                    System.out.println("Неверный выбор статуса");
                }
            }
        }
        return CarStatus.values()[choice - 1];
    }

    private void printSearchResults(List<Car> result) {
        for (Car car : result) System.out.println(car);
    }
}
