package ru.bell.javaBellSchoolMay25.entities.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponseDto {
    private String contract_number;
    private BigDecimal amount;
    private String status;
}
