package ru.bell.javaBellSchoolMay25.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@Data
public class Payment implements Comparable<Payment> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentNumber;

    @ManyToOne
    @JoinColumn(name = "contract_number", nullable = false)
    private Contract contract;

    @Column(nullable = false, precision = 12, scale = 2)  // check precision
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Override
    public int compareTo(Payment o) {
        return Long.compare(this.paymentNumber, o.paymentNumber);
    }
}