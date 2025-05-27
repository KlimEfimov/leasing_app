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

public class ClientRepository implements Repository<Client>{

    @Override
    public void saveEntitiesToFile(List<Client> clients) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CLIENTS_FILE_PATH).toFile();
            mapper.writeValue(file, clients);
            System.out.println("Клиент успешно сохранен в файл!");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public List<Client> loadEntitiesFromFile() {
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
}
