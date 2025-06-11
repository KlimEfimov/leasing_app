package ru.bell.javaBellSchoolMay25.entities;

import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
public class Payment implements Comparable<Payment> {
    private long id;
    private String contract_number;
    private BigDecimal amount;
    private PaymentStatus status;

    @Override
    public int compareTo(Payment o) {
        return Long.compare(this.id, o.id);
    }
}
