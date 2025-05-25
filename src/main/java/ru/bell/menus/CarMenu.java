package ru.bell.menus;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.LeasingConsoleApp;
import ru.bell.entities.Car;
import ru.bell.entities.CarStatus;
import ru.bell.util.Constants;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CarMenu {

    private final Scanner scanner;

    private final List<Car> cars = loadCarsFromFile();

    public CarMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showCarMenu() {
        while (true) {
            System.out.println("\nУправление автомобилями");
            System.out.println("1. Добавить автомобиль");
            System.out.println("2. Список всех автомобилей");
            System.out.println("3. Поиск по критериям");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice(scanner);

            switch (choice) {
                case 1 -> addCar();
                case 2 -> listAllCars();
                case 3 -> new CarSearchService(cars, scanner, this).showSearchMenu();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    private void addCar() {
        Car car = new Car(
                setVin(),
                setBrand(),
                setModel(),
                setYear(),
                setPrice(),
                CarStatus.AVAILABLE);
        saveCarToFile(car);
        System.out.println("Автомобиль добавлен! (Статус: доступен)");
    }

    private void listAllCars() {
        for (Car car : cars) System.out.println(car);
    }

    private String setVin() {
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

    public String setBrand() {
        System.out.println("Марка: ");
        return scanner.nextLine();
    }

    public String setModel() {
        System.out.println("Модель: ");
        return scanner.nextLine();
    }

    public int setYear() {
        int year = -1;
        while (year == -1) {
            System.out.println("Год выпуска: ");
            year = LeasingConsoleApp.readUserChoice(scanner);
            if (!isYearCorrect(year) && year != -1) {
                System.out.println("Неверный год выпуска");
                year = -1;
            }
        }
        return year;
    }

    private BigDecimal setPrice() {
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
        try {
            List<String> vins = Files.readAllLines(Paths.get(Constants.VINS_FILE_PATH));
            for (String v : vins) if (v.equals(vin)) return false;
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при чтении vins.txt: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isYearCorrect(int year) {
        return year >= Constants.MIN_MANUFACTURING_YEAR && year <= Constants.MAX_MANUFACTURING_YEAR;
    }

    private void saveCarToFile(Car car) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
            cars.add(car);
            mapper.writeValue(file, cars);
            System.out.println("Автомобиль успешно сохранен в файл!");
            saveVinToFile(car.getVin());
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveVinToFile(String vin) {
        try (FileWriter fw = new FileWriter(Constants.VINS_FILE_PATH, true)) {
            fw.write(vin + "\n");
            System.out.println("VIN успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи VIN: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static List<Car> loadCarsFromFile() {
        List<Car> cars = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
            cars = file.exists()
                    ? mapper.readValue(file, new TypeReference<>() {})
                    : new ArrayList<>();
        }  catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }
        return cars;
    }
}
