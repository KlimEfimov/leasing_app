package ru.bell.hw3.services;

import ru.bell.hw3.entities.Client;
import ru.bell.hw3.util.Constants;

import java.util.Scanner;

public class ClientService {
    private final ru.bell.hw3.repositories.ClientRepository clientRepository = new ru.bell.hw3.repositories.ClientRepository();
    Scanner scanner = new Scanner(System.in);

    public void addClient() {
        String passport = "";
        String phone = "";
        String name = requestName();
        while (passport.isEmpty()) {
            passport = requestPassport();
            if (!isPassportUnique(passport)) {
                passport = "";
                System.out.println("Клиент с таким паспортом уже зарегистрирован.");
            }
        }
        while (phone.isEmpty()) {
            phone = requestPhone();
            if (!isPhoneUnique(phone)) {
                phone = "";
                System.out.println("Клиент с таким номером уже зарегистрирован.");
            }
        }
        Client client = new Client(name, passport, phone);
        clientRepository.saveClient(client);
        System.out.println("Клиент добавлен! (ID: " + clientRepository.findLastId() + ")");
    }


    public void listAllClients() {
        for (Client client : clientRepository.findAll()) System.out.println(client);
    }

    private boolean isPassportCorrect(String passport) {
        return passport.matches(Constants.PASSPORT_REGEX);
    }

    private boolean isPassportUnique(String passport) {
        return !clientRepository.isPassportExist(passport);
    }

    private boolean isPhoneCorrect(String phoneNumber) {
        return phoneNumber.matches(Constants.PHONE_REGEX);
    }

    private boolean isPhoneUnique(String phoneNumber) {
        return !clientRepository.isPhoneExist(phoneNumber);
    }

    public String requestName() {
        System.out.println("ФИО: ");
        return scanner.nextLine();
    }

    public String requestPassport() {
        System.out.println("Паспорт: ");
        String passport = "";
        while (passport.isEmpty()) {
            passport = scanner.nextLine().replaceAll("\\s+", "");
            if (!isPassportCorrect(passport)) {
                System.out.println("Неверный номер паспорта.");
                passport = "";
            }
        }
        return passport;
    }

    public String requestPhone() {
        System.out.println("Телефон: ");
        String phone = "";
        while (phone.isEmpty()) {
            phone = scanner.nextLine().replaceAll("\\s+", "").replaceAll("[()]", "");
            if (!isPhoneCorrect(phone)) {
                System.out.println("Неверный номер телефона.");
                phone = "";
            }
        }
        return phone;
    }
}