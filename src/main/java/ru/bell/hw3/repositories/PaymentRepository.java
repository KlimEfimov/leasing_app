package ru.bell.hw3.repositories;

import ru.bell.hw3.entities.Payment;
import ru.bell.hw3.entities.PaymentStatus;
import ru.bell.hw3.util.DBConnection;
import ru.bell.hw3.util.Queries;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentRepository {

    private final Connection connection = DBConnection.getConnection();

    public List<Payment> findAllByContractID(String  contractID) {
        List<Payment> payments = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(Queries.PAYMENTS_FIND_BY_CONTRACT_ID)) {
            statement.setString(1, contractID);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) payments.add(mapResultSetToEntity(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска: " + e.getMessage());
        }
        return payments;
    }

    public void savePayments(List<Payment> payments) {
        for (Payment payment : payments) savePayment(payment);
    }

    private void savePayment(Payment payment) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.PAYMENTS_SAVE_PAYMENT)) {
            statement.setString(1, payment.getContract_number());
            statement.setBigDecimal(2, payment.getAmount());
            statement.setString(3, payment.getStatus().getDescription());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean updatePayment(Payment payment) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.PAYMENTS_UPDATE_PAYMENT)) {
            statement.setString(1, payment.getContract_number());
            statement.setBigDecimal(2, payment.getAmount());
            statement.setString(3, payment.getStatus().getDescription());
            statement.setObject(4, payment.getId(), Types.BIGINT);
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean deletePayments(String contractID) {
        try (PreparedStatement statement = connection.prepareStatement(Queries.PAYMENTS_DELETE_PAYMENTS_BY_CONTRACT_ID)) {
            statement.setString(1, contractID);
            int affectedRows = statement.executeUpdate();
            System.out.println("Deleted " + affectedRows + " payments");
            return affectedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }





    private Payment mapResultSetToEntity(ResultSet resultSet) {
        try {
            return new Payment(
                    resultSet.getLong("payment_id"),
                    resultSet.getString("contract_number"),
                    resultSet.getBigDecimal("amount"),
                    PaymentStatus.fromDescription(resultSet.getString("status"))
            );
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}