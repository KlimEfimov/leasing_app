package ru.bell.hw1.services;

import ru.bell.hw1.entities.Client;
import ru.bell.hw1.util.Constants;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ClientSearchService {

    private final Scanner scanner = new Scanner(System.in);
    private final ClientService clientService;

    private final List<Client> clients;

    public ClientSearchService(ClientService clientService) {
        this.clientService = clientService;
        clients = clientService.getClients();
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

}
