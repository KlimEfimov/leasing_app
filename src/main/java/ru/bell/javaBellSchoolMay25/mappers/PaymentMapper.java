package ru.bell.javaBellSchoolMay25.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.bell.javaBellSchoolMay25.entities.Payment;
import ru.bell.javaBellSchoolMay25.entities.PaymentStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.response.PaymentResponseDto;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(source = "status.description", target = "status")
    PaymentResponseDto paymentToPaymentResponseDto(Payment payment);
}