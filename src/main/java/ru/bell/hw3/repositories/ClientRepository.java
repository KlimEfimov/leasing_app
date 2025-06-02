package ru.bell.hw3.repositories;

import ru.bell.hw3.entities.Client;
import ru.bell.hw3.util.DBConnection;
import ru.bell.hw3.util.Queries;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository {

    private final Connection connection = DBConnection.getConnection();

    public List<Client> findAll() {
        List<Client> clients = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(Queries.CLIENTS_FIND_ALL)
        ) {
            while (resultSet.next()) clients.add(mapResultSetToEntity(resultSet));
        } catch (SQLException e) {
            System.err.println("Ошибка при загрузке cars: " + e.getMessage());
        }
        return clients;
    }

    public Optional<Client> findById(long id) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.CLIENTS_FIND_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToEntity(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Client> findByName(String name) {
        List<Client> clients = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CLIENTS_FIND_BY_NAME)) {
            statement.setString(1, "%" + name + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) clients.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return clients;
    }

    public List<Client> findByPassport(String passport) {
        List<Client> clients = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CLIENTS_FIND_BY_PASSPORT)) {
            statement.setString(1, "%" + passport + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) clients.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return clients;
    }

    public List<Client> findByPhone(String phoneNumber) {
        List<Client> clients = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.CLIENTS_FIND_BY_PHONE)) {
            statement.setString(1, "%" + phoneNumber + "%");
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) clients.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return clients;
    }

    public void saveClient(Client client) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.CLIENTS_SAVE_CLIENT)) {
            statement.setString(1, client.getName());
            statement.setString(2, client.getPassport());
            statement.setString(3, client.getPhone());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean updateClient(Client client) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.CARS_UPDATE_CAR)) {
            statement.setString(1, client.getName());
            statement.setString(2, client.getPassport());
            statement.setString(3, client.getPhone());
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public long findLastId() {
        try(Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(Queries.CLIENTS_FIND_LAST_ID)) {
            resultSet.next();
            return resultSet.getLong("id");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isPassportExist(String passport) {
        try(PreparedStatement statement = connection.prepareStatement(Queries.FIND_PASSPORT)) {
            statement.setString(1, passport);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isPhoneExist(String phoneNumber) {
        try(PreparedStatement statement = connection.prepareStatement(Queries.FIND_PHONE)) {
            statement.setString(1, phoneNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Client mapResultSetToEntity(ResultSet resultSet) {
        try {
            return new Client(
                    resultSet.getLong("id"),
                    resultSet.getString("full_name"),
                    resultSet.getString("passport_number"),
                    resultSet.getString("phone")
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}