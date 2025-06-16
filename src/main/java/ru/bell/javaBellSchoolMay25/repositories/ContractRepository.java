package ru.bell.javaBellSchoolMay25.repositories;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.ContractStatus;
import ru.bell.javaBellSchoolMay25.entities.LeasingContract;
import ru.bell.javaBellSchoolMay25.services.ContractService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@Component
public class ContractRepository {
    private final ObjectMapper mapper = new ObjectMapper();

    public LeasingContract saveContract(LeasingContract contract) {
        try {
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File folder = new File(Constants.CONTRACTS_DIR_PATH);
            if (!folder.exists()) folder.mkdirs();
            String fullPath = Constants.CONTRACTS_DIR_PATH + ContractService.generateFileName(contract.getId()) + ".json";
            File file = new File(fullPath);
            mapper.writeValue(file, contract);
            return mapper.readValue(file, LeasingContract.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new LeasingContract(0, null, null, 0, null, null, null);
    }

    public List<LeasingContract> findActiveContracts() {
        Path dir = Paths.get(Constants.CONTRACTS_DIR_PATH);
        try (Stream<Path> fileStream = Files.list(dir)) {
            List<File> files = fileStream.map(Path::toFile).toList();
            List<LeasingContract> activeContracts = new ArrayList<>();
            for (File file : files) {
                LeasingContract leasingContract = mapper.readValue(file, LeasingContract.class);
                if (leasingContract.getStatus() == ContractStatus.ACTIVE) activeContracts.add(leasingContract);
            }
            return activeContracts;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return List.of();
    }

    public List<LeasingContract> findContractsByClientId(long clientId) {
        Path dir = Paths.get(Constants.CONTRACTS_DIR_PATH);
        try (Stream<Path> fileStream = Files.list(dir)) {
            List<File> files = fileStream.map(Path::toFile).toList();
            List<LeasingContract> clientContracts = new ArrayList<>();
            for (File file : files) {
                LeasingContract leasingContract = mapper.readValue(file, LeasingContract.class);
                if (leasingContract.getClient().getId() == clientId) clientContracts.add(leasingContract);
            }
            return clientContracts;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return List.of();
    }

    public LeasingContract closeContractById(String contractId) {
        try {
            File file = Paths.get(Constants.CONTRACTS_DIR_PATH + ContractService.generateFileName(Long.parseLong(contractId)) + ".json").toFile();
            LeasingContract leasingContract = mapper.readValue(file, LeasingContract.class);
            leasingContract.setStatus(ContractStatus.CLOSED);
            saveContract(leasingContract);
            return leasingContract;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public LeasingContract findContractById(String contractId) {
        try {
            File file = Paths.get(Constants.CONTRACTS_DIR_PATH + contractId + ".json").toFile();
            return mapper.readValue(file, LeasingContract.class);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<String> loadContractsNames() {
        File contractsDir = new File(Constants.CONTRACTS_DIR_PATH);
        String[] namesArray = contractsDir.list();
        if (namesArray == null) return List.of();
        return Arrays.stream(namesArray).sorted().toList();
    }
}
