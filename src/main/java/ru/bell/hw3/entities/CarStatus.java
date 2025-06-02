package ru.bell.hw3.entities;

public enum CarStatus {
    AVAILABLE("Доступен"),
    LEASED("В лизинге");

    private final String description;

    CarStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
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