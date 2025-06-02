package ru.bell.hw3.util;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class DBInitializer {
    private static boolean isDBInitialized = false;

    public void initializeDB() {
        Connection connection = DBConnection.getAdminConnection();
        if (!databaseExists(connection)) executeScript(connection, Constants.DB_CREATE_DB_PATH);
        DBConnection.closeAdminConnection();
        connection = DBConnection.getConnection();
        if (!isTableExist(connection, "cars")) executeScript(connection, Constants.DB_CREATE_TABLE_CARS_PATH);
        if (!isTableExist(connection, "clients")) executeScript(connection, Constants.DB_CREATE_TABLE_CLIENTS_PATH);
        if (!isTableExist(connection, "payments")) executeScript(connection, Constants.DB_CREATE_TABLE_PAYMENTS_PATH);
    }

    public CompletableFuture<Void> initializeDBAsync() {
        return CompletableFuture.runAsync(() -> {
            try {
                this.initializeDB();
                System.out.println("База данных успешно инициализирована.");
                isDBInitialized = true;
            } catch (Exception e) {
                System.err.println("Инициализация базы данных не удалась: " + e.getMessage());
                throw new RuntimeException("Ошибка асинхронной инициализации", e);
            }

        });
    }

    private boolean databaseExists(Connection adminConnection) {
        try (Statement statement = adminConnection.createStatement();
             ResultSet resultSet = statement.executeQuery(Queries.CHECK_DB)) {
            return resultSet.next();
        } catch (SQLException e) {
            System.err.println("Ошибка проверки существования БД: " + e.getMessage());
            return false;
        }
    }

    private void executeScript(Connection connection, String script) {
        try (InputStream inputStream = DBInitializer.class.getClassLoader().getResourceAsStream(script);
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        Statement statement = connection.createStatement()) {
            String sqlScript = reader.lines().collect(Collectors.joining("\n"));
            List<String> scripts = Arrays.asList(sqlScript.split(";"));
            for (String sqlCommand : scripts) {
                if (!sqlCommand.trim().isEmpty()) {
                    statement.execute(sqlCommand);
                }
            }
        } catch (IOException | SQLException | NullPointerException e) {
            System.err.println("Error executing script " + script + ": " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    public static boolean isTableExist(Connection connection, String table) {
        try (PreparedStatement preparedStatement = connection.prepareStatement(Queries.CHECK_TABLE)) {
            preparedStatement.setString(1, table);
            ResultSet resultSet = preparedStatement.executeQuery();
            resultSet.next();
            return resultSet.getBoolean(1);
        } catch (SQLException e) {
            System.err.println("Error executing table " + table + ": " + e.getMessage());
            return false;
        }
    }

    public static boolean isDBInitialized() {
        return isDBInitialized;
    }
}