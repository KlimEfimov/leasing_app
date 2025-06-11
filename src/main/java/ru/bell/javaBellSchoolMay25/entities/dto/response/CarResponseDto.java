package ru.bell.javaBellSchoolMay25.entities.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarResponseDto {
    private String vin;
    private String brand;
    private String model;
    private int manufacture_year;
    private BigDecimal price;
    private String status;
}
