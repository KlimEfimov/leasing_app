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

public class CarRepository implements Repository<Car> {

    private final ObjectMapper mapper = new ObjectMapper();

    public void saveEntitiesToFile(List<Car> cars) {
        try {
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
            mapper.writeValue(file, cars);
            System.out.println("Автомобиль успешно сохранен в файл!");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Car> loadEntitiesFromFile() {
        List<Car> cars = new ArrayList<>();
        try {
//            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            File file = Paths.get(Constants.CARS_FILE_PATH).toFile();
            cars = file.exists()
                    ? mapper.readValue(file, new TypeReference<>() {})
                    : new ArrayList<>();
        }  catch (IOException e) {
            System.out.println("Ошибка при загрузке: " + e.getMessage());
            e.printStackTrace();
        }
        return cars;
    }

}
