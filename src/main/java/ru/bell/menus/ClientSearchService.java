package ru.bell.menus;

import ru.bell.LeasingConsoleApp;
import ru.bell.entities.Client;
import ru.bell.util.Constants;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ClientSearchService {

    private final List<Client> clients;
    private final Scanner scanner;
    private final ClientMenu menu;

    public ClientSearchService(List<Client> clients, Scanner scanner, ClientMenu menu) {
        this.clients = clients;
        this.scanner = scanner;
        this.menu = menu;
    }

    public void showSearchMenu() {
        while (true) {
            System.out.println("\nПоиск клиентов");
            System.out.println("1. Поиск по ФИО");
            System.out.println("2. Поиск по паспорту");
            System.out.println("0. Назад");
            System.out.print("Выберите критерий поиска: ");
            int choice = LeasingConsoleApp.readUserChoice(scanner);
            switch (choice) {
                case 1 -> printSearchResults(searchByName(menu.setName()));
                case 2 -> printSearchResults(searchByPassport(menu.setPassport()));
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public Client showSearchMenuForContracts() {
        List<Client> clientList;
        Client client = null;
        while (client == null) {
            System.out.println("\nПоиск клиентов");
            System.out.println("1. Поиск по телефону");
            System.out.println("2. Поиск по ФИО");
            System.out.println("3. Поиск по ID");
            System.out.print("Выберите критерий поиска: ");
            int choice = LeasingConsoleApp.readUserChoice(scanner);
            switch (choice) {
                case 1 -> {
                    clientList = searchByPhone(menu.setPhone());
                    if (!clientList.isEmpty()) client = clientList.getFirst();
                    else System.out.println("Пользователь с таким телефоном не найден.");
                }
                case 2 -> {
                    clientList = searchByName(menu.setName());
                    if (!clientList.isEmpty()) {
                        if (clientList.size() == 1) client = clientList.getFirst();
                        else {
                            for (int i = 1; i <= clientList.size(); i++) System.out.println(i + ". " + clientList.get(i - 1));
                            client = clientList.get(requestIndex(clientList.size()) - 1);
                        }
                    } else System.out.println("Пользователи с таким именем не найдены.");
                }
                case 3 -> {
                    clientList = searchByID(requestID());
                    if (!clientList.isEmpty()) client = clientList.getFirst();
                    else System.out.println("Пользователь с таким ID не найден.");
                }
                default -> System.out.println("Неверный выбор!");
            }
        }
        return client;
    }

    public List<Client> searchByName(String name) {
        return clients.stream()
                .filter(client -> client.getName().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }

    public List<Client> searchByPhone(String phone) {
        return clients.stream()
                .filter(client -> client.getPhone().equals(phone))
                .collect(Collectors.toList());
    }

    public List<Client> searchByID(long id) {
        return clients.stream()
                .filter(client -> client.getId() == id)
                .collect(Collectors.toList());
    }

    private long requestID() {
        String input = "";
        long id = -1;
        while (id == -1) {
            System.out.print("Введите ID: ");
            input = scanner.nextLine().trim();
            if (!input.matches(Constants.POSITIVE_INT)) System.out.println("Неверный ввод, введите число");
            else id = Long.parseLong(input);
        }
        return id;
    }

    public List<Client> searchByPassport(String passport) {
        return clients.stream()
                .filter(client -> client.getPassport().equals(passport))
                .collect(Collectors.toList());
    }

    private int requestIndex(int size) {
        int choice = -1;
        while (choice == -1) {
            System.out.println("Введите номер пользователя из списка: ");
            choice = LeasingConsoleApp.readUserChoice(scanner);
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
