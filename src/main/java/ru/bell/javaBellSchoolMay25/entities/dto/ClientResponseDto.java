package ru.bell.javaBellSchoolMay25.entities.dto;

public record ClientResponseDto(
        String id,
        String fullName,
        String passportNumber,
        String phone
) {
}
