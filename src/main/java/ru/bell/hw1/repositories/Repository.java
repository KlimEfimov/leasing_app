package ru.bell.hw1.repositories;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface Repository<T> {

    void setEntities(List<T> entities);

    CompletableFuture<List<T>> getEntities();

}
