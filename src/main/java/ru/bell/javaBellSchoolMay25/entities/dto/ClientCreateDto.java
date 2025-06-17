package ru.bell.javaBellSchoolMay25.entities.dto;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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






//@Id
//@GeneratedValue(strategy = GenerationType.IDENTITY)
//private Long id;
//
//@Column(nullable = false)
//private String fullName;
//
//@Column(nullable = false, unique = true)
//@ValidPassport
//private String passportNumber;
//
//@Column(nullable = false, unique = true)
//private String phone;