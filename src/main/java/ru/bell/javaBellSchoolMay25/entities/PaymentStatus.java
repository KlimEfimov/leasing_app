package ru.bell.javaBellSchoolMay25.entities;

import lombok.Getter;

@Getter
public enum PaymentStatus {
    PAID("Оплачен"),
    NOT_PAID("Не оплачен");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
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
