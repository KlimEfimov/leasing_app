package ru.bell.javaBellSchoolMay25.entities.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRegisterDto {
    private String contractId;
    private String amount;
}