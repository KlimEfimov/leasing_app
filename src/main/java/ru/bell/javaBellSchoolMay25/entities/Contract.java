package ru.bell.javaBellSchoolMay25.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "contracts")
@Data
@EqualsAndHashCode
public class Contract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long contractNumber;

    @ManyToOne
    @JoinColumn(name = "vin", nullable = false)
    private Car car;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal initialPayment;

    @Column(nullable = false)
    private int leaseTermMonths;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal annualRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;
}
