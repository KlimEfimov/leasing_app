package ru.bell.javaBellSchoolMay25.util;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class DBInitializer2 {

    @Value("${spring.datasource.url}")
    private String targetDbUrl;

    @Value("${spring.datasource.initialization.url}")
    private String initDbUrl;

    @Value("${spring.datasource.initialization.username}")
    private String initUsername;

    @Value("${spring.datasource.initialization.password}")
    private String initPassword;

    @PostConstruct
    public void init() throws Exception {
        DataSource initDataSource = DataSourceBuilder.create()
                .url(initDbUrl)
                .username(initUsername)
                .password(initPassword)
                .driverClassName("org.postgresql.Driver")
                .build();
        try(Connection initConnection = initDataSource.getConnection()) {
            String dbName = extractDbName(targetDbUrl);
            if (!databaseExists(initConnection, dbName)) createDatabase(initConnection, dbName);
            try (Connection targetConnection = DriverManager.getConnection(
                    targetDbUrl,
                    initUsername,
                    initPassword)) {
                if (!tableExists(targetConnection, "cars")) createTable(targetConnection, Constants.DB_CREATE_TABLE_CARS_PATH);
                if (!tableExists(targetConnection, "clients")) createTable(targetConnection, Constants.DB_CREATE_TABLE_CLIENTS_PATH);
                if (!tableExists(targetConnection, "payments")) createTable(targetConnection, Constants.DB_CREATE_TABLE_PAYMENTS_PATH);
            }
        }
        System.out.println("Database initialized successfully");
    }

    private boolean tableExists(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, tableName, null)) {
            return rs.next();
        }
    }

    private void createTable(Connection conn, String path) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(loadSqlScript(path)); // Ваш DDL
        }
    }

    private String extractDbName(String jdbcUrl) {
        return jdbcUrl.substring(jdbcUrl.lastIndexOf('/') + 1);
    }

    private boolean databaseExists(Connection conn, String dbName) throws SQLException {
        try (Statement statement = conn.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + dbName + "'")) {
            return resultSet.next();
        }
    }

    private void createDatabase(Connection conn, String dbName) throws SQLException {
        try (Statement statement = conn.createStatement()) {
            statement.executeUpdate("CREATE DATABASE " + dbName);
        }
    }

    private String loadSqlScript(String scriptPath) {
        try {
            return new BufferedReader(
                    new InputStreamReader(
                            new ClassPathResource(scriptPath).getInputStream()
                    )
            ).lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load SQL script", e);
        }
    }
}
