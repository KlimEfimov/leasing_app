package ru.bell.hw3.services;

import ru.bell.hw3.entities.Car;
import ru.bell.hw3.entities.CarStatus;
import ru.bell.hw3.repositories.CarRepository;
import ru.bell.hw3.util.DBConnection;

import java.util.List;
import java.util.Scanner;

public class CarSearchService {
    private final Scanner scanner = new Scanner(System.in);
    private final CarService carService;
    private final CarRepository carRepository = new CarRepository(DBConnection.getConnection());

    public CarSearchService(ru.bell.hw3.services.CarService carService) {
        this.carService = carService;
    }

    public Car searchByVin() {
        return carRepository.findByVin(requestVin()).orElse(null);
    }

    private String requestVin() {
        System.out.print("Введите VIN: ");
        return scanner.nextLine().trim().toUpperCase();
    }

    public List<Car> searchByBrand() {
        return carRepository.findByBrand(carService.requestBrand());
    }

    public List<Car> searchByModel() {
        return carRepository.findByModel(carService.requestModel());
    }

    public List<Car> searchByYear() {
        return carRepository.findByYear(carService.requestYear());
    }

    public List<Car> searchByStatus() {
        return carRepository.findByStatus(requestStatus());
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