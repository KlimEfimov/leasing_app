package ru.bell.hw3.entities;

import java.math.BigDecimal;

public class Payment implements Comparable<Payment> {

    private long id;
    private String contract_number;
    private BigDecimal amount;
    private PaymentStatus status;

    public Payment() {}

    public Payment(long id, String contract_number, BigDecimal amount, PaymentStatus status) {
        this.id = id;
        this.contract_number = contract_number;
        this.amount = amount;
        this.status = status;
    }

    public Payment(String contract_number, BigDecimal amount, PaymentStatus status) {
        this.contract_number = contract_number;
        this.amount = amount;
        this.status = status;
    }

    public Payment(BigDecimal amount, PaymentStatus status) {
        this.amount = amount;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getContract_number() {
        return contract_number;
    }

    public void setContract_number(String contract_number) {
        this.contract_number = contract_number;
    }

    @Override
    public String toString() {
        return amount + " ₽ [" + status.getDescription() + ']';
    }

    public String toStringWithId() {
        return amount + " ₽ [" + status.getDescription() + ']' + id;
    }

    @Override
    public int compareTo(Payment o) {
        return Long.compare(this.id, o.id);
    }
}