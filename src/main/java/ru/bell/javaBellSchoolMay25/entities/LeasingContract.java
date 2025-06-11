package ru.bell.javaBellSchoolMay25.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class LeasingContract {
    private long id;
    private Car car;
    private Client client;
    private int leaseTerm;
    private BigDecimal initialPayment;
    private BigDecimal annualRate;
    private ContractStatus status;
}
