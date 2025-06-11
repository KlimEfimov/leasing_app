package ru.bell.javaBellSchoolMay25.entities.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.bell.javaBellSchoolMay25.entities.Client;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContractResponseDto {
    private long id;
    private CarResponseDto car;
    private Client client;
    private int leaseTerm;
    private BigDecimal initialPayment;
    private BigDecimal annualRate;
    private String status;
    private String monthlyPayment;
}
