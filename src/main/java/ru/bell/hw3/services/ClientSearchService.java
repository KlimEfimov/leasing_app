package ru.bell.hw3.services;

import ru.bell.hw3.LeasingConsoleApp;
import ru.bell.hw3.entities.Client;
import ru.bell.hw3.repositories.ClientRepository;
import ru.bell.hw3.util.Constants;

import java.util.List;
import java.util.Scanner;

public class ClientSearchService {
    private final Scanner scanner = new Scanner(System.in);
    private final ClientService clientService;
    private final ru.bell.hw3.repositories.ClientRepository clientRepository = new ru.bell.hw3.repositories.ClientRepository();

    public ClientSearchService(ClientService clientService) {
        this.clientService = clientService;
    }

    public List<Client> searchByName() {
        return clientRepository.findByName(clientService.requestName());
    }

    public List<Client> searchByPhone() {
        return clientRepository.findByPhone(clientService.requestPhone());
    }

    public Client searchByID() {
        return clientRepository.findById(requestID()).orElse(null);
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

    public List<Client> searchByPassport() {
        return clientRepository.findByPassport(clientService.requestPassport());
    }

    public Client searchClientForContract(int choice) {
        List<Client> clientList;
        switch (choice) {
            case 1 -> {
                clientList = searchByPhone();
                if (!clientList.isEmpty()) {
                    if (clientList.size() == 1) return clientList.getFirst();
                    else {
                        for (int i = 1; i <= clientList.size(); i++) System.out.println(i + ". " + clientList.get(i - 1));
                        return clientList.get(requestIndex(clientList.size()) - 1);
                    }
                }
                else System.out.println("Пользователь с таким телефоном не найден.");
            }
            case 2 -> {
                clientList = searchByName();
                if (!clientList.isEmpty()) {
                    if (clientList.size() == 1) return clientList.getFirst();
                    else {
                        for (int i = 1; i <= clientList.size(); i++) System.out.println(i + ". " + clientList.get(i - 1));
                        return clientList.get(requestIndex(clientList.size()) - 1);
                    }
                } else System.out.println("Пользователи с таким именем не найдены.");
            }
            case 3 -> {
                Client client = searchByID();
                if (client != null) return client;
                else System.out.println("Пользователь с таким ID не найден.");
            }
            default -> System.out.println("Неверный выбор!");
        }
        return null;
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
}