package ru.bell.hw1.menus;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.services.PaymentService;

public class PaymentMenu {

    private final PaymentService paymentService = new PaymentService();

    public void showPaymentMenu() {
        while (true) {
            System.out.println("\nУправление платежами");
            System.out.println("1. Зарегистрировать платеж");
            System.out.println("2. История платежей по договору");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice();

            switch (choice) {
                case 1 -> paymentService.registerPayment();
                case 2 -> paymentService.historyByContract();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

}
