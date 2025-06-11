package ru.bell.javaBellSchoolMay25.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.Payment;
import ru.bell.javaBellSchoolMay25.entities.PaymentStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentRegisterDto;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentSaveDto;
import ru.bell.javaBellSchoolMay25.services.PaymentService;
import ru.bell.javaBellSchoolMay25.util.Queries;

import java.sql.ResultSet;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PaymentRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ContractRepository contractRepository;
    private final CarRepository carRepository;

    public boolean savePayment(PaymentSaveDto payment) {
        int result = jdbcTemplate.update(Queries.PAYMENTS_SAVE_PAYMENT,
                payment.getContract_number(),
                payment.getAmount(),
                payment.getStatus());
        return result > 0;
    }

    public List<Payment> findAllByContractID(String contractID) {
        return jdbcTemplate.query(Queries.PAYMENTS_FIND_BY_CONTRACT_ID,
                ps -> ps.setString(1, contractID),
                this::mapRow);
    }

    public Payment registerPayment(PaymentRegisterDto paymentRegisterDto) {
        String formattedContractId = PaymentService.formatContractId(paymentRegisterDto.getContractId());
        List<Payment> payments = findAllByContractID(formattedContractId).stream().sorted().toList();
        Payment firstUnpaid = payments.stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.NOT_PAID)
                .findFirst().orElse(null);
        if (firstUnpaid != null) {
            jdbcTemplate.update(Queries.PAYMENTS_UPDATE_PAYMENT_STATUS_BY_ID,
                    PaymentStatus.PAID.getDescription(),
                    firstUnpaid.getId());
            if (firstUnpaid.equals(payments.getLast())) finalizeLastPayment(firstUnpaid.getContract_number());
            return findPaymentById(firstUnpaid.getId());
        }
        return null;
    }

    private void finalizeLastPayment(String contractID) {
        String vin = contractRepository.findContractById(contractID).getCar().getVin();
        contractRepository.closeContractById(contractID);
        carRepository.updateCarStatus(vin, CarStatus.AVAILABLE);
    }

    private Payment findPaymentById(long id) {
        List<Payment> payments = jdbcTemplate.query(Queries.PAYMENTS_FIND_BY_ID,
                ps -> ps.setLong(1, id),
                this::mapRow);
        return payments.stream().findFirst().orElse(null);
    }

    private Payment mapRow(ResultSet resultSet, int rowNumber) {
        try {
            return new Payment(
                    resultSet.getLong("payment_id"),
                    resultSet.getString("contract_number"),
                    resultSet.getBigDecimal("amount"),
                    PaymentStatus.fromDescription(resultSet.getString("status"))
            );
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
