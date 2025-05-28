package ru.bell.hw1.repositories;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.hw1.entities.Car;
import ru.bell.hw1.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class CarRepository implements Repository<Car> {
    private final ObjectMapper mapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(Constants.threadsQuantity);
    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>();

    private volatile List<Car> cachedCars = null;

    public CarRepository() {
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
//            try { Thread.sleep(7000); } catch (InterruptedException ignored) {}
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
            cachedCars = file.exists()
                    ? mapper.readValue(file, new TypeReference<>() {})
                    : new ArrayList<>();
        }  catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void saveEntities(List<Car> cars) {
        try {
            cachedCars = cars;
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
//            try { Thread.sleep(15000); } catch (InterruptedException ignored) {}
            mapper.writeValue(file, cachedCars);
            System.out.println("Автомобиль успешно сохранен в файл!");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public CompletableFuture<List<Car>> getEntities() {
        CompletableFuture<List<Car>> future = new CompletableFuture<>();
        if (cachedCars != null) future.complete(new ArrayList<>(cachedCars));
        else {
//            try { Thread.sleep(7000); } catch (InterruptedException ignored) {}
            taskQueue.add(() -> {
                try {
                    loadEntities();
                    future.complete(new ArrayList<>(cachedCars));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }

        return future;
    }

    public void setEntities(List<Car> cars) {
        taskQueue.add(() -> saveEntities(cars));
    }
}