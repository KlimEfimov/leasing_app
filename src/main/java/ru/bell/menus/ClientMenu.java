package ru.bell.menus;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.LeasingConsoleApp;
import ru.bell.entities.Client;
import ru.bell.util.Constants;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ClientMenu {

    private final Scanner scanner;
    private final List<Client> clients = loadClientsFromFile();
    private long lastID = findLastId();

    public ClientMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showClientMenu() {
        while (true) {
            System.out.println("\nУправление клиентами");
            System.out.println("1. Добавить клиента");
            System.out.println("2. Список клиентов");
            System.out.println("3. Поиск по ФИО/паспорту");
            System.out.println("0. Назад");
            System.out.print("Выберите действие: ");

            int choice = LeasingConsoleApp.readUserChoice(scanner);

            switch (choice) {
                case 1 -> addClient();
                case 2 -> listAllClients();
                case 3 -> new ClientSearchService(clients, scanner, this).showSearchMenu();
                case 0 -> { return; }
                default -> System.out.println("Неверный выбор!");
            }
        }
    }

    public void addClient() {
        String passport = "";
        String phone = "";
        String name = setName();
        while (passport.isEmpty()) {
            passport = setPassport();
            if (!isPassportUnique(passport)) passport = "";
        }
        while (phone.isEmpty()) {
            phone = setPhone();
            if (!isPhoneUnique(phone)) phone = "";
        }
        Client client = new Client(++lastID, name, passport, phone);
        saveClientToFile(client);
        System.out.println("Клиент добавлен! (ID: " + lastID + ")");
    }
    public void listAllClients() {
        for (Client client : clients) System.out.println(client);
    }

    public static List<Client> loadClientsFromFile() {
        List<Client> clientsList = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CLIENTS_FILE_PATH).toFile();
            clientsList = file.exists()
                    ? mapper.readValue(file, new TypeReference<>() {})
                    : new ArrayList<>();
        }  catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }
        return clientsList;
    }

    private void saveClientToFile(Client client) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CLIENTS_FILE_PATH).toFile();
            clients.add(client);
            mapper.writeValue(file, clients);
            System.out.println("Клиент успешно сохранен в файл!");
            savePassportToFile(client.getPassport() + "\n");
            savePhoneToFile(client.getPhone() + "\n");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void savePassportToFile(String passport) {
        try (FileWriter fw = new FileWriter(Constants.PASSPORTS_FILE_PATH, true)) {
            fw.write(passport);
            System.out.println("Паспорт успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи паспорта: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void savePhoneToFile(String phone) {
        try (FileWriter fw = new FileWriter(Constants.PHONES_FILE_PATH, true)) {
            fw.write(phone);
            System.out.println("Номер телефона успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи номера телефона: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private long findLastId() {
        if (clients.isEmpty()) return 0;
        else return clients.getLast().getId();
    }

    private boolean isPassportCorrect(String passport) {
        return passport.matches(Constants.PASSPORT_REGEX);
    }

    private boolean isPassportUnique(String passport) {
        try {
            List<String> passports = Files.readAllLines(Paths.get(Constants.PASSPORTS_FILE_PATH));
            for (String p : passports) if (p.equals(passport)) {
                System.out.println("Клиент с указанным паспортом уже зарегистрирован.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при чтении passports.txt: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean isPhoneCorrect(String phoneNumber) {
        return phoneNumber.matches(Constants.PHONE_REGEX);
    }

    private boolean isPhoneUnique(String phoneNumber) {
        try {
            List<String> phones = Files.readAllLines(Paths.get(Constants.PHONES_FILE_PATH));
            for (String p : phones) if (p.equals(phoneNumber)) {
                System.out.println("Клиент с указанным номером телефона уже зарегистрирован.");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("Ошибка при чтении phones.txt: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public String setName() {
        System.out.println("ФИО: ");
        return scanner.nextLine();
    }

    public String setPassport() {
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

    public String setPhone() {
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
