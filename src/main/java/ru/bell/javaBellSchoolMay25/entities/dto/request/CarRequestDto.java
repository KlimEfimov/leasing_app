package ru.bell.javaBellSchoolMay25.entities.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarRequestDto {
    private String vin;
    private String brand;
    private String model;
    private String manufacture_year;
    private String price;
    private String status;




}
