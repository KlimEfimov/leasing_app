package ru.bell.javaBellSchoolMay25.entities;

import lombok.Getter;

@Getter
public enum ContractStatus {
    ACTIVE("Активен"),
    CLOSED("Закрыт");

    private final String description;

    ContractStatus(String description) {
        this.description = description;
    }
}
