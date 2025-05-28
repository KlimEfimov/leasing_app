package ru.bell.hw1.menus;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.entities.Client;
import ru.bell.hw1.services.ClientSearchService;
import ru.bell.hw1.services.ClientService;

import java.util.List;

public class ClientMenu {

    private final ClientService clientService = new ClientService();
    private final ClientSearchService clientSearchService = new ClientSearchService(clientService);

    public void showClientMenu() {
        clientService.loadData();
        clientSearchService.loadData();
        while (true) {
            System.out.println("\nУправление клиентами");
            System.out.println("1. Добавить клиента");
            System.out.println("2. Список клиентов");
            System.out.println("3. Поиск по ФИО/паспорту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");
            int choice = LeasingConsoleApp.readUserChoice();
            if (clientService.isDataLoading()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }
            switch (choice) {
                case 1 -> clientService.addClient();
                case 2 -> clientService.listAllClients();
                case 3 -> showClientSearchMenu();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public void showClientSearchMenu() {
        while (true) {
            System.out.println("\nПоиск клиентов");
            System.out.println("1. Поиск по ФИО");
            System.out.println("2. Поиск по паспорту");
            System.out.println("0. Назад");
            System.out.print("Выберите критерий поиска: ");
            int choice = LeasingConsoleApp.readUserChoice();
            if (clientSearchService.isDataLoading()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }
            switch (choice) {
                case 1 -> printSearchResults(clientSearchService.searchByName());
                case 2 -> printSearchResults(clientSearchService.searchByPassport());
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public Client showClientSearchMenuForContracts() {
        clientSearchService.loadData();
        Client client = null;
        while (client == null) {
            System.out.println("\nПоиск клиентов");
            System.out.println("1. Поиск по телефону");
            System.out.println("2. Поиск по ФИО");
            System.out.println("3. Поиск по ID");
            System.out.print("Выберите критерий поиска: ");
            int choice = LeasingConsoleApp.readUserChoice();
            if (clientSearchService.isDataLoading()) {
                System.out.println("Данные еще загружаются, пожалуйста, подождите...");
                continue;
            }
            client = clientSearchService.searchClientForContract(choice);
        }
        return client;
    }

    private void printSearchResults(List<Client> result) {
        for (int i = 1; i <= result.size(); i++) System.out.println(result.get(i-1));
    }
}