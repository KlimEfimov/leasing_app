package ru.bell.javaBellSchoolMay25.entities.dto.response;

public record ClientResponseDto(
        String id,
        String fullName,
        String passportNumber,
        String phone
) {
}
