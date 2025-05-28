package ru.bell.hw1.services;

import ru.bell.hw1.LeasingConsoleApp;
import ru.bell.hw1.entities.Client;
import ru.bell.hw1.repositories.ClientRepository;
import ru.bell.hw1.util.Constants;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class ClientSearchService {
    private final Scanner scanner = new Scanner(System.in);
    private final ClientService clientService;
    private final ClientRepository clientRepository = new ClientRepository();

    private List<Client> clients = null;
    private volatile boolean isDataLoading = false;

    public ClientSearchService(ClientService clientService) {
        this.clientService = clientService;
    }

    public CompletableFuture<Void> loadData() {
        if (isDataLoading) {
            return CompletableFuture.completedFuture(null);
        }
        isDataLoading = true;
        return CompletableFuture.allOf(
                clientRepository.getEntities()
                        .thenAccept(loadedClients -> clients = loadedClients)
        ).whenComplete((res, ex) -> isDataLoading = false);
    }

    public boolean isDataLoading() {
        return isDataLoading;
    }

    public List<Client> searchByName() {
        String name = clientService.requestName();
        return clients.stream()
                .filter(client -> client.getName().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }

    public List<Client> searchByPhone() {
        String phone = clientService.requestPhone();
        return clients.stream()
                .filter(client -> client.getPhone().equals(phone))
                .collect(Collectors.toList());
    }

    public List<Client> searchByID() {
        long id = requestID();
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

    public List<Client> searchByPassport() {
        String passport = clientService.requestPassport();
        return clients.stream()
                .filter(client -> client.getPassport().equals(passport))
                .collect(Collectors.toList());
    }

    public Client searchClientForContract(int choice) {
        List<Client> clientList;
        switch (choice) {
            case 1 -> {
                clientList = searchByPhone();
                if (!clientList.isEmpty()) return clientList.getFirst();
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
                clientList = searchByID();
                if (!clientList.isEmpty()) return clientList.getFirst();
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