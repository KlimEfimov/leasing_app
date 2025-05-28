package ru.bell.hw1.menus;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.services.PaymentService;

public class PaymentMenu {

    private final PaymentService paymentService = new PaymentService();

    public void showPaymentMenu() {
        paymentService.loadData();
        while (true) {
            System.out.println("\nУправление платежами");
            System.out.println("1. Зарегистрировать платеж");
            System.out.println("2. История платежей по договору");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice = LeasingConsoleApp.readUserChoice();
            if (paymentService.isDataLoading()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }
            switch (choice) {
                case 1 -> paymentService.processPayment();
                case 2 -> paymentService.historyByContract();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }
}