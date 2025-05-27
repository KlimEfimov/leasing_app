package ru.bell.hw1.services;

import ru.bell.hw1.entities.Client;
import ru.bell.hw1.repositories.AuxReposirory;
import ru.bell.hw1.repositories.ClientRepository;
import ru.bell.hw1.util.Constants;

import java.util.List;
import java.util.Scanner;

public class ClientService {

    private final ClientRepository clientRepository = new ClientRepository();
    private final AuxReposirory auxReposirory = new AuxReposirory();

    Scanner scanner = new Scanner(System.in);
    private final List<Client> clients = clientRepository.loadEntitiesFromFile();
    private long lastID = findLastId();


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
        Client client = new Client(++lastID, name, passport, phone);
        clients.add(client);
        clientRepository.saveEntitiesToFile(clients);
        auxReposirory.savePassport(passport);
        auxReposirory.savePhone(phone);
        System.out.println("Клиент добавлен! (ID: " + lastID + ")");
    }


    public void listAllClients() {
        for (Client client : clients) System.out.println(client);
    }

    private long findLastId() {
        if (clients.isEmpty()) return 0;
        else return clients.getLast().getId();
    }

    private boolean isPassportCorrect(String passport) {
        return passport.matches(Constants.PASSPORT_REGEX);
    }

    private boolean isPassportUnique(String passport) {
        List<String> passports = auxReposirory.getPassports();
        return !passports.contains(passport);
    }

    private boolean isPhoneCorrect(String phoneNumber) {
        return phoneNumber.matches(Constants.PHONE_REGEX);
    }

    private boolean isPhoneUnique(String phoneNumber) {
        List<String> phones = auxReposirory.getPhones();
        return !phones.contains(phoneNumber);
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

    public List<Client> getClients() {
        return clients;
    }
}
