package ru.bell.hw1.menus;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.services.ContractService;

public class ContractMenu {

    private final ContractService contractService = new ContractService();

    public void showContractMenu() {
        contractService.loadData();
        while (true) {
            System.out.println("\nУправление договорами");
            System.out.println("1. Создать договор");
            System.out.println("2. Активные договоры");
            System.out.println("3. История по клиенту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice = LeasingConsoleApp.readUserChoice();
            if (contractService.isDataLoading()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }
            switch (choice) {
                case 1 -> contractService.createContract();
                case 2 -> contractService.listActiveContracts();
                case 3 -> contractService.historyByClient();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }
}