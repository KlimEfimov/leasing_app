package ru.bell.hw1.repositories;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.hw1.entities.Client;
import ru.bell.hw1.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ClientRepository implements Repository<Client> {
    private final ObjectMapper mapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(Constants.threadsQuantity);
    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>();

    private volatile List<Client> cachedClients = null;

    public ClientRepository() {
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

    private void loadEntities() {
        try {
//            try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
            File file = Paths.get(Constants.CLIENTS_FILE_PATH).toFile();
            cachedClients = file.exists()
                    ? mapper.readValue(file, new TypeReference<>() {})
                    : new ArrayList<>();
        }  catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void saveEntities(List<Client> clients) {
        try {
            cachedClients = clients;
//            try { Thread.sleep(15000); } catch (InterruptedException ignored) {}
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CLIENTS_FILE_PATH).toFile();
            mapper.writeValue(file, cachedClients);
            System.out.println("Клиент успешно сохранен в файл!");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public CompletableFuture<List<Client>> getEntities() {
        CompletableFuture<List<Client>> future = new CompletableFuture<>();
        if (cachedClients != null) { future.complete(new ArrayList<>(cachedClients));
        } else {
            taskQueue.add(() -> {
                try {
                    loadEntities();
                    future.complete(new ArrayList<>(cachedClients));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }
        return future;
    }

    public void setEntities(List<Client> clients) {
        taskQueue.add(() -> saveEntities(clients));
    }
}