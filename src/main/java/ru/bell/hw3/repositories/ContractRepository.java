package ru.bell.hw3.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.hw3.entities.LeasingContract;
import ru.bell.hw3.services.ContractService;
import ru.bell.hw3.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ContractRepository {
    private final ObjectMapper mapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(Constants.threadsQuantity);
    private final static BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>();

    private volatile List<LeasingContract> cachedContracts = null;
    private volatile List<String> cachedContractNames = null;

    public ContractRepository() {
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
        Path dir = Paths.get(Constants.CONTRACTS_DIR_PATH);
//        try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
        try (Stream<Path> fileStream = Files.list(dir)) {
            List<File> files = fileStream.map(Path::toFile).collect(Collectors.toList());
            List<LeasingContract> contracts = new ArrayList<>();
            for (File file : files) {
                LeasingContract leasingContract = mapper.readValue(file, LeasingContract.class);
                contracts.add(leasingContract);
            }
            cachedContracts = contracts;
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadContractsNames() {
        File contractsDir = new File(Constants.CONTRACTS_DIR_PATH);
//        try { Thread.sleep(4000); } catch (InterruptedException ignored) {}
        cachedContractNames = Arrays.stream(Objects.requireNonNull(contractsDir.list()))
                .sorted()
                .toList();
    }

    private void saveContractToFile(LeasingContract contract) {
        try {
            cachedContracts.add(contract);
//            try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            String fullPath = Constants.CONTRACTS_DIR_PATH + ContractService.generateFileName(contract.getId()) + ".json";
            File file = new File(fullPath);
            mapper.writeValue(file, contract);
            System.out.println("Объект сохранён в файл: " + fullPath);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public CompletableFuture<List<String>> getCachedContractNames() {
        CompletableFuture<List<String>> future = new CompletableFuture<>();
        if (cachedContractNames != null) future.complete(new ArrayList<>(cachedContractNames));
        else {
            taskQueue.add(() -> {
                try {
                    loadContractsNames();
                    future.complete(new ArrayList<>(cachedContractNames));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }
        return future;
    }

    public CompletableFuture<List<LeasingContract>> getEntities() {
        CompletableFuture<List<LeasingContract>> future = new CompletableFuture<>();
        if (cachedContracts != null) future.complete(new ArrayList<>(cachedContracts));
        else {
            taskQueue.add(() -> {
                try {
                    loadEntities();
                    future.complete(new ArrayList<>(cachedContracts));
                } catch (Exception e) {
                    future.completeExceptionally(e);
                }
            });
        }
        return future;
    }

    public void setEntity(LeasingContract contract) {
        taskQueue.add(() -> saveContractToFile(contract));
    }
}