package ru.bell.hw1.repositories;

import ru.bell.hw1.entities.Car;

import java.util.List;

public interface Repository<T> {

    void saveEntitiesToFile(List<T> entities);

    List<T> loadEntitiesFromFile();

}
