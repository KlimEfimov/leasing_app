package ru.bell.hw1.repositories;

import ru.bell.hw1.util.Constants;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class AuxReposirory {

    public List<String> getVins() {
        List<String> vins = new ArrayList<>();
        try {
            vins = Files.readAllLines(Paths.get(Constants.VINS_FILE_PATH));
        } catch (IOException e) {
            System.out.println("Ошибка при чтении vins.txt: " + e.getMessage());
            e.printStackTrace();
        }
        return vins;
    }

    public void saveVin(String vin) {
        try (FileWriter fw = new FileWriter(Constants.VINS_FILE_PATH, true)) {
            fw.write(vin + "\n");
            System.out.println("VIN успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи VIN: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String> getPassports() {
        List<String> passports = new ArrayList<>();
        try {
            passports = Files.readAllLines(Paths.get(Constants.PASSPORTS_FILE_PATH));
        } catch (IOException e) {
            System.out.println("Ошибка при чтении passports.txt: " + e.getMessage());
            e.printStackTrace();
        }
        return passports;
    }

    public void savePassport(String passport) {
        try (FileWriter fw = new FileWriter(Constants.PASSPORTS_FILE_PATH, true)) {
            fw.write(passport);
            System.out.println("Паспорт успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи паспорта: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<String> getPhones() {
        List<String> phones = new ArrayList<>();
        try {
            phones = Files.readAllLines(Paths.get(Constants.PHONES_FILE_PATH));
        } catch (IOException e) {
            System.out.println("Ошибка при чтении phones.txt: " + e.getMessage());
            e.printStackTrace();
        }
        return phones;
    }

    public void savePhone(String phone) {
        try (FileWriter fw = new FileWriter(Constants.PHONES_FILE_PATH, true)) {
            fw.write(phone);
            System.out.println("Номер телефона успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи номера телефона: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
