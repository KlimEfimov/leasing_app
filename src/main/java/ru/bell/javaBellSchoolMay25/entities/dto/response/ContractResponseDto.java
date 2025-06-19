package ru.bell.javaBellSchoolMay25.entities.dto.response;

public record ContractResponseDto(
        String contractNumber,
        CarResponseDto car,
        ClientResponseDto client,
        String initialPayment,
        String leaseTermMonths,
        String annualRate,
        String monthlyPayment,
        String status
) {

}
