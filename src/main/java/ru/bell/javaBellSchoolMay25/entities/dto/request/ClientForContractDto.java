package ru.bell.javaBellSchoolMay25.entities.dto.request;

import ru.bell.javaBellSchoolMay25.validation.client.ValidPassport;
import ru.bell.javaBellSchoolMay25.validation.client.ValidPhone;

public record ClientForContractDto(
        String id,
        String fullName,
        @ValidPassport
        String passportNumber,
        @ValidPhone
        String phone
) {
}
