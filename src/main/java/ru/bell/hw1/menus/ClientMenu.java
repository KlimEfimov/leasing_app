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
        while (true) {
            System.out.println("\nУправление клиентами");
            System.out.println("1. Добавить клиента");
            System.out.println("2. Список клиентов");
            System.out.println("3. Поиск по ФИО/паспорту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice();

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
            switch (choice) {
                case 1 -> printSearchResults(clientSearchService.searchByName());
                case 2 -> printSearchResults(clientSearchService.searchByPassport());
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public Client showClientSearchMenuForContracts() {
        List<Client> clientList;
        Client client = null;
        while (client == null) {
            System.out.println("\nПоиск клиентов");
            System.out.println("1. Поиск по телефону");
            System.out.println("2. Поиск по ФИО");
            System.out.println("3. Поиск по ID");
            System.out.print("Выберите критерий поиска: ");
            int choice = LeasingConsoleApp.readUserChoice();
            switch (choice) {
                case 1 -> {
                    clientList = clientSearchService.searchByPhone();
                    if (!clientList.isEmpty()) client = clientList.getFirst();
                    else System.out.println("Пользователь с таким телефоном не найден.");
                }
                case 2 -> {
                    clientList = clientSearchService.searchByName();
                    if (!clientList.isEmpty()) {
                        if (clientList.size() == 1) client = clientList.getFirst();
                        else {
                            for (int i = 1; i <= clientList.size(); i++) System.out.println(i + ". " + clientList.get(i - 1));
                            client = clientList.get(requestIndex(clientList.size()) - 1);
                        }
                    } else System.out.println("Пользователи с таким именем не найдены.");
                }
                case 3 -> {
                    clientList = clientSearchService.searchByID();
                    if (!clientList.isEmpty()) client = clientList.getFirst();
                    else System.out.println("Пользователь с таким ID не найден.");
                }
                default -> System.out.println("Неверный выбор!");
            }
        }
        return client;
    }

    private int requestIndex(int size) {
        int choice = -1;
        while (choice == -1) {
            System.out.println("Введите номер пользователя из списка: ");
            choice = LeasingConsoleApp.readUserChoice();
            if ((choice > size || choice < 1) && choice != -1) {
                System.out.println("Выберите номер из списка");
                choice = -1;
            }
        }
        return choice;
    }

    private void printSearchResults(List<Client> result) {
        for (int i = 1; i <= result.size(); i++) System.out.println(result.get(i-1));
    }
}
