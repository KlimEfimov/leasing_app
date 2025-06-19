package ru.bell.javaBellSchoolMay25.entities.dto.response;

public record PaymentResponseDto(
        String paymentNumber,
        String contractNumber,
        String amount,
        String status
) {
}

