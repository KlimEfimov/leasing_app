package ru.bell.javaBellSchoolMay25.entities.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentSaveDto {
    private String contract_number;
    private BigDecimal amount;
    private String status;
}