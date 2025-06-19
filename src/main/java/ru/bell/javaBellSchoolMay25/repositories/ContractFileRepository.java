package ru.bell.javaBellSchoolMay25.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Repository;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.entities.ContractStatus;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Path;
import java.util.stream.Stream;

@Repository
public class ContractFileRepository {

    private final ObjectMapper mapper = new ObjectMapper();

    public Contract save(Contract contract) {
        try {
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File folder = new File(Constants.CONTRACTS_DIR_PATH);
            if (!folder.exists()) folder.mkdirs();
            String fullPath = Constants.CONTRACTS_DIR_PATH + contract.getContractNumber() + ".json";
            File file = new File(fullPath);
            mapper.writeValue(file, contract);
            return mapper.readValue(file, Contract.class);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Contract findByContractNumber(Long contractNumber) {
        try {
            String fullPath = Constants.CONTRACTS_DIR_PATH + contractNumber + ".json";
            File file = new File(fullPath);
            return mapper.readValue(file, Contract.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Contract> findAllActive() {
        List<Contract> activeContracts = new ArrayList<>();
        for (Contract contract : findAll()) {
            if (contract.getStatus() == ContractStatus.ACTIVE) activeContracts.add(contract);
        }
        return activeContracts;
    }

    public List<Contract> findAllByClientId(Long clientId) {
        List<Contract> contracts = new ArrayList<>();
        for (Contract contract : findAll()) {
            if (contract.getClient().getId().equals(clientId)) contracts.add(contract);
        }
        return contracts;
    }

    private List<Contract> findAll() {
        Path dir = Paths.get(Constants.CONTRACTS_DIR_PATH);
        List<Contract> contracts = new ArrayList<>();
        try (Stream<Path> fileStream = Files.list(dir)) {
            List<File> files = fileStream.map(Path::toFile).toList();
            for (File file : files) contracts.add(mapper.readValue(file, Contract.class));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return contracts;
    }
}
