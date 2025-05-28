package ru.bell.hw1.services;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.entities.Car;
import ru.bell.hw1.entities.CarStatus;
import ru.bell.hw1.repositories.AuxRepository;
import ru.bell.hw1.repositories.CarRepository;
import ru.bell.hw1.util.Constants;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

public class CarService {
    private final CarRepository carRepository = new CarRepository();
    private final AuxRepository auxRepository = new AuxRepository();
    private final Scanner scanner = new Scanner(System.in);

    private volatile List<Car> cars = null;
    private volatile List<String> vins = null;
    private volatile boolean isDataLoading = false;

    public CompletableFuture<Void> loadData() {
        if (isDataLoading) {
            return CompletableFuture.completedFuture(null);
        }
        isDataLoading = true;
        return CompletableFuture.allOf(
                carRepository.getEntities()
                        .thenAccept(loadedCars -> cars = loadedCars),
                auxRepository.getCachedVins()
                        .thenAccept(loadedVins -> vins = loadedVins)
        ).whenComplete((res, ex) -> isDataLoading = false);
    }

    public boolean isDataLoading() {
        return isDataLoading;
    }

    public void addCar() {
        Car car = new Car(
                requestVin(),
                requestBrand(),
                requestModel(),
                requestYear(),
                requestPrice(),
                CarStatus.AVAILABLE);
        cars.add(car);
        auxRepository.setNewVin(car.getVin());
        carRepository.setEntities(cars);
        System.out.println("Автомобиль добавлен! (Статус: доступен)");
    }

    public void listAllCars() {for (Car car : cars) System.out.println(car);}

    private String requestVin() {
        String vin = "";
        String aux;
        while (vin.equals("")) {
            System.out.println("Введите VIN (17 символов): ");
            aux = scanner.nextLine();
            if (!isVinCorrect(aux)) System.out.println("Неверный VIN");
            else {
                if (!isVinUnique(aux)) System.out.println("Автомобиль с таким VIM уже существует");
                else vin = aux;
            }
        }
        return vin;
    }

    public String requestBrand() {
        System.out.println("Марка: ");
        return scanner.nextLine();
    }

    public String requestModel() {
        System.out.println("Модель: ");
        return scanner.nextLine();
    }

    public int requestYear() {
        int year = -1;
        while (year == -1) {
            System.out.println("Год выпуска: ");
            year = LeasingConsoleApp.readUserChoice();
            if (!isYearCorrect(year) && year != -1) {
                System.out.println("Неверный год выпуска");
                year = -1;
            }
        }
        return year;
    }

    private BigDecimal requestPrice() {
        BigDecimal price = BigDecimal.ZERO;
        String aux;
        while (price.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Стоимость: ");
            aux = scanner.nextLine();
            if (aux.matches(Constants.POSITIVE_BIGDECIMAL)) price = new BigDecimal(aux.replaceAll(",", "."));
            else System.out.println("Неверная стоимость");
        }
        return price;
    }

    private boolean isVinCorrect(String vin) {
        if (vin == null || vin.length() != 17) return false;
        return vin.matches(Constants.VIN_REGEX);
    }

    private boolean isVinUnique(String vin) {
        return !vins.contains(vin);
    }

    public static boolean isYearCorrect(int year) {
        return year >= Constants.MIN_MANUFACTURING_YEAR && year <= Constants.MAX_MANUFACTURING_YEAR;
    }
}