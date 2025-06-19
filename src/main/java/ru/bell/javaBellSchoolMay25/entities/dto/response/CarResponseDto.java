package ru.bell.javaBellSchoolMay25.entities.dto.response;

public record CarResponseDto(
        String vin,
        String brand,
        String model,
        String year,
        String price,
        String status
) {}
