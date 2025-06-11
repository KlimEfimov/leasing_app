package ru.bell.javaBellSchoolMay25.entities;

import lombok.Getter;

@Getter
public enum CarStatus {
    AVAILABLE("Доступен"),
    LEASED("В лизинге");

    private final String description;

    CarStatus(String description) {
        this.description = description;
    }

    public static CarStatus fromDescription(String description) {
        for (CarStatus status : values()) {
            if (status.description.equals(description)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + description);
    }
}
