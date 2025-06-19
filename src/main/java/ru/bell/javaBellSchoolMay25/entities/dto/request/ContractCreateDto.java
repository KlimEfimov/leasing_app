package ru.bell.javaBellSchoolMay25.entities.dto.request;

import jakarta.validation.Valid;

public record ContractCreateDto(
        @Valid
        CarCreateDto car,
        @Valid
        ClientForContractDto client,
        String initialPayment,
        String leaseTermMonths,
        String annualRate
) {
}