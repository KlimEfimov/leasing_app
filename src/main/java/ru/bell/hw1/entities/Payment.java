package ru.bell.hw1.entities;

import java.math.BigDecimal;

public class Payment {

    private long id;
    private BigDecimal amount;
    private PaymentStatus status;

    public Payment() {}

    public Payment(long id, BigDecimal amount, PaymentStatus status) {
        this.id = id;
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

    @Override
    public String toString() {
        return amount + " ₽ [" + status.getDescription() + ']';
    }
}
