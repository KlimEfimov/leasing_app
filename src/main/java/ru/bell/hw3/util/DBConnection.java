package ru.bell.hw3.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static Connection connection;
    private static Connection adminConnection;

    public static Connection getConnection() {
        if (connection != null) {
            return connection;
        }
        connect();
        return connection;
    }

    public static Connection getAdminConnection() {
        if (adminConnection != null) {
            return adminConnection;
        }
        connectAdmin();
        return adminConnection;
    }

    private static void connect() {
        try {
            Properties properties = new Properties();
            properties.load(new FileInputStream(Constants.DB_PROPERTIES_PATH));
            connection = DriverManager.getConnection(properties.getProperty("postgres.url"),
                    properties.getProperty("postgres.user"),
                    properties.getProperty("postgres.password"));
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void connectAdmin() {
        try {
            Properties properties = new Properties();
            properties.load(new FileInputStream(Constants.DB_PROPERTIES_PATH));
            adminConnection = DriverManager.getConnection(properties.getProperty("postgres.admin_url"),
                    properties.getProperty("postgres.user"),
                    properties.getProperty("postgres.password"));
        } catch (IOException e) {
            e.printStackTrace();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static void closeAdminConnection() {
        try {
            adminConnection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}