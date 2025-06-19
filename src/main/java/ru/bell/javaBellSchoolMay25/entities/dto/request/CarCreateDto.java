package ru.bell.javaBellSchoolMay25.entities.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.bell.javaBellSchoolMay25.validation.car.ValidPrice;
import ru.bell.javaBellSchoolMay25.validation.car.ValidVin;
import ru.bell.javaBellSchoolMay25.validation.car.ValidYear;

public record CarCreateDto(
        @ValidVin
        String vin,

        @NotBlank
        @Size(max = 50)
        String brand,

        @NotBlank
        @Size(max = 50)
        String model,

        @ValidYear
        String year,

        @ValidPrice
        String price
) {
}
