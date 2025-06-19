package ru.bell.javaBellSchoolMay25.entities.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.bell.javaBellSchoolMay25.validation.client.ValidPassport;
import ru.bell.javaBellSchoolMay25.validation.client.ValidPhone;

public record ClientCreateDto(

        @NotBlank
        @Size(max = 50)
        String fullName,

        @NotBlank
        @ValidPassport
        String passportNumber,

        @NotBlank
        @ValidPhone
        String phone
) {
}