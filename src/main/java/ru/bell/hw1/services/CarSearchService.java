package ru.bell.hw1.services;

import ru.bell.hw1.entities.Car;
import ru.bell.hw1.entities.CarStatus;
import ru.bell.hw1.repositories.CarRepository;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class CarSearchService {
    private final Scanner scanner = new Scanner(System.in);
    private final CarService carService;
    private final CarRepository carRepository = new CarRepository();

    private List<Car> cars = null;
    private volatile boolean isDataLoading = false;

    public CarSearchService(CarService carService) {
        this.carService = carService;
    }

    public CompletableFuture<Void> loadData() {
        if (isDataLoading) {
            return CompletableFuture.completedFuture(null);
        }
        isDataLoading = true;
        return CompletableFuture.allOf(
                carRepository.getEntities()
                        .thenAccept(loadedCars -> cars = loadedCars)
        ).whenComplete((res, ex) -> isDataLoading = false);
    }

    public boolean isDataLoading() {
        return isDataLoading;
    }

    public List<Car> searchByVin() {
        String vin = requestVin();
        if (cars == null) {
            System.out.println("Данные еще загружаются, пожалуйста, подождите...");
            return List.of();
        }
        return cars.stream()
                .filter(car -> car.getVin().toLowerCase().contains(vin))
                .collect(Collectors.toList());
    }

    private String requestVin() {
        System.out.print("Введите VIN или часть VIN: ");
        return scanner.nextLine().trim().toLowerCase();
    }

    public List<Car> searchByBrand() {
        String brand = carService.requestBrand();
        return cars.stream()
                .filter(car -> car.getBrand().equalsIgnoreCase(brand))
                .collect(Collectors.toList());
    }

    public List<Car> searchByModel() {
        String model = carService.requestModel();
        return cars.stream()
                .filter(car -> car.getModel().equalsIgnoreCase(model))
                .collect(Collectors.toList());
    }

    public List<Car> searchByYear() {
        int year = carService.requestYear();
        return cars.stream()
                .filter(car -> car.getYear() == year)
                .collect(Collectors.toList());
    }

    public List<Car> searchByStatus() {
        CarStatus status = requestStatus();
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
}