package ru.bell.hw3.menus;

import ru.bell.hw3.repositories.CarRepository;
import ru.bell.hw3.services.CarSearchService;
import ru.bell.hw3.services.CarService;
import ru.bell.hw3.util.DBConnection;

import java.util.Scanner;

public class MainMenu {
    public void showMainMenu() {
        System.out.println("\nГлавное меню");
        System.out.println("1. Управление автомобилями");
        System.out.println("2. Управление клиентами");
        System.out.println("3. Управление договорами");
        System.out.println("4. Управление платежами");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    public void processMainMenu(int choice) {
        switch (choice) {
            case 1 -> {
                Scanner scanner = new Scanner(System.in);
                CarRepository carRepository = new CarRepository(DBConnection.getConnection());
                CarService carService = new CarService(scanner, carRepository);
                CarSearchService carSearchService = new CarSearchService(carService);
                CarMenu carMenu = new CarMenu(carService, carSearchService);
                carMenu.showCarMenu();
            }
            case 2 -> {
                ClientMenu clientMenu = new ClientMenu();
                clientMenu.showClientMenu();
            }
            case 3 -> {
                ContractMenu contractMenu = new ContractMenu();
                contractMenu.showContractMenu();
            }
            case 4 -> {
                PaymentMenu paymentMenu = new PaymentMenu();
                paymentMenu.showPaymentMenu();
            }
            case 0 -> System.exit(0);
            default -> System.out.println("Неверный выбор!");
        }
    }
}