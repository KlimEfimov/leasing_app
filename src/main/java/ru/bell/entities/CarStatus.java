package ru.bell.entities;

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
}
