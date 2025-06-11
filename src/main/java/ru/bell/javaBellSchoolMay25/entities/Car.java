package ru.bell.javaBellSchoolMay25.entities;

import java.math.BigDecimal;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Car {
    private String vin;
    private String brand;
    private String model;
    private int manufacture_year;
    private BigDecimal price;
    private CarStatus status;
}
