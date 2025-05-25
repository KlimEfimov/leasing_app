package ru.bell.menus;

import java.util.Scanner;

public class MainMenu {

    private final Scanner scanner;

    public MainMenu(Scanner scanner) {
        this.scanner = scanner;
    }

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
                CarMenu carMenu = new CarMenu(scanner);
                carMenu.showCarMenu();
            }
            case 2 -> {
                ClientMenu clientMenu = new ClientMenu(scanner);
                clientMenu.showClientMenu();
            }
            case 3 -> {
                ContractMenu contractMenu = new ContractMenu(scanner);
                contractMenu.showContractMenu();
            }
            case 4 -> {
                PaymentMenu paymentMenu = new PaymentMenu(scanner);
                paymentMenu.showPaymentMenu();
            }
            case 0 -> System.exit(0);
            default -> System.out.println("Неверный выбор!");
        }
    }
}
