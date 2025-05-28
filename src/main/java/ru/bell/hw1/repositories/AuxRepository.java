package ru.bell.hw1.repositories;

import ru.bell.hw1.util.Constants;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class AuxRepository {
    private final ExecutorService executor = Executors.newFixedThreadPool(Constants.threadsQuantity);
    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>();

    private volatile List<String> cachedVins = null;
    private volatile List<String> cachedPassports = null;
    private volatile List<String> cachedPhones = null;

    public AuxRepository() {
        executor.submit(this::processTasks);
    }

    private void processTasks() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Runnable task = taskQueue.take();
                task.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void loadVins() {
        try {
//            try { Thread.sleep(10000); } catch (InterruptedException ignored) {}
            cachedVins = Files.readAllLines(Paths.get(Constants.VINS_FILE_PATH));
        } catch (IOException e) {
            System.out.println("Ошибка при чтении vins.txt: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadPassports() {
        try {
//            try { Thread.sleep(10000); } catch (InterruptedException ignored) {}
            cachedPassports = Files.readAllLines(Paths.get(Constants.PASSPORTS_FILE_PATH));
        } catch (IOException e) {
            System.out.println("Ошибка при чтении passports.txt: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadPhones() {
        try {
            cachedPhones = Files.readAllLines(Paths.get(Constants.PHONES_FILE_PATH));
        } catch (IOException e) {
            System.out.println("Ошибка при чтении phones.txt: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveVin(String vin) {
        try (FileWriter fw = new FileWriter(Constants.VINS_FILE_PATH, true)) {
            cachedVins.add(vin);
            fw.write(vin + "\n");
            System.out.println("VIN успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи VIN: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void savePassport(String passport) {
        try (FileWriter fw = new FileWriter(Constants.PASSPORTS_FILE_PATH, true)) {
            cachedPassports.add(passport);
//            try { Thread.sleep(10000); } catch (InterruptedException ignored) {}
            fw.write(passport);
            System.out.println("Паспорт успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи паспорта: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void savePhone(String phone) {
        try (FileWriter fw = new FileWriter(Constants.PHONES_FILE_PATH, true)) {
            cachedPhones.add(phone);
            fw.write(phone);
            System.out.println("Номер телефона успешно добавлен в файл");
        } catch (IOException e) {
            System.err.println("Ошибка при записи номера телефона: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public CompletableFuture<List<String>> getCachedVins() {
        CompletableFuture<List<String>> future = new CompletableFuture<>();
        if (cachedVins != null) future.complete(new ArrayList<>(cachedVins));
        else {
            taskQueue.add(() -> {
                try {
                    loadVins();
                    future.complete(new ArrayList<>(cachedVins));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }
        return future;
    }

    public CompletableFuture<List<String>> getCachedPassports() {
        CompletableFuture<List<String>> future = new CompletableFuture<>();
        if (cachedPassports != null) future.complete(new ArrayList<>(cachedPassports));
        else {
            taskQueue.add(() -> {
                try {
                    loadPassports();
                    future.complete(new ArrayList<>(cachedPassports));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }
        return future;
    }

    public CompletableFuture<List<String>> getCachedPhones() {
        CompletableFuture<List<String>> future = new CompletableFuture<>();
        if (cachedPhones != null) future.complete(new ArrayList<>(cachedPhones));
        else {
            taskQueue.add(() -> {
                try {
                    loadPhones();
                    future.complete(new ArrayList<>(cachedPhones));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }
        return future;
    }

    public void setNewVin(String vin) {
        taskQueue.add(() -> saveVin(vin));
    }

    public void setNewPassport(String passport) {
        taskQueue.add(() -> savePassport(passport));
    }

    public void setNewPhone(String phone) {
        taskQueue.add(() -> savePhone(phone));
    }
}