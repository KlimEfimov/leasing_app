package ru.bell.javaBellSchoolMay25.mappers;

import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Payment;
import ru.bell.javaBellSchoolMay25.entities.PaymentStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.response.PaymentResponseDto;

@Component
public class PaymentMapper {

    public PaymentResponseDto mapToResponseDto(Payment payment) {
        return new PaymentResponseDto(
                String.valueOf(payment.getPaymentNumber()),
                String.valueOf(payment.getContract().getContractNumber()),
                String.valueOf(payment.getAmount()),
                payment.getStatus() == PaymentStatus.PAID ? "Оплачен" : "Не оплачен"
        );
    }
}
