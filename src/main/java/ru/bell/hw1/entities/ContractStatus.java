package ru.bell.hw1.entities;

public enum ContractStatus {
    ACTIVE("Активен"),
    CLOSED("Закрыт");

    private final String description;

    ContractStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
