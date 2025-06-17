package ru.bell.javaBellSchoolMay25.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.bell.javaBellSchoolMay25.validation.car.ValidPrice;
import ru.bell.javaBellSchoolMay25.validation.car.ValidVin;
import ru.bell.javaBellSchoolMay25.validation.car.ValidYear;

import java.math.BigDecimal;

@Entity
@Table(name = "cars")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Car {
    @Id
    @ValidVin
    @Column(name = "vin", length = 17)
    private String vin;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
//    @ValidYear
    private int year;

    @Column(nullable = false, precision = 12, scale = 2)  // check precision
//    @ValidPrice
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarStatus status;
}
