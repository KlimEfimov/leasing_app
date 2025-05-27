package ru.bell.hw1.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.bell.hw1.entities.LeasingContract;
import ru.bell.hw1.services.ContractService;
import ru.bell.hw1.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ContractRepository {

    public List<String> loadContractsNames() {
        File contractsDir = new File(Constants.CONTRACTS_DIR_PATH);
        return Arrays.stream(Objects.requireNonNull(contractsDir.list()))
                .sorted()
                .toList();
    }

    public List<LeasingContract> loadContractsFromFiles() {
        Path dir = Paths.get(Constants.CONTRACTS_DIR_PATH);
        ObjectMapper objectMapper = new ObjectMapper();
        List<LeasingContract> contracts = new ArrayList<>();
        try (Stream<Path> fileStream = Files.list(dir)) {
            List<File> files = fileStream.map(Path::toFile).collect(Collectors.toList());
            for (File file : files) {
                LeasingContract leasingContract = objectMapper.readValue(file, LeasingContract.class);
                contracts.add(leasingContract);
            }
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            e.printStackTrace();
        }
        return contracts;
    }

    public LeasingContract loadContractFromFile(String contractId) {
        LeasingContract contract = null;
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            File file = Paths.get(Constants.CONTRACTS_DIR_PATH + contractId + ".json").toFile();
            contract = objectMapper.readValue(file, LeasingContract.class);
        } catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }
        return contract;
    }

    public void saveContractToFile(LeasingContract contract) {
        try {
            ObjectMapper mapper = new ObjectMapper();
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

}
