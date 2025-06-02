package ru.bell.hw3.entities;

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

    public static PaymentStatus fromDescription(String description) {
        for (PaymentStatus status : values()) {
            if (status.description.equals(description)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + description);
    }
}