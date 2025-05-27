package ru.bell.hw1.entities;

public enum PaymentStatus {
    PAID("Оплачен"),
    NOT_PAID("Не оплачен");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
