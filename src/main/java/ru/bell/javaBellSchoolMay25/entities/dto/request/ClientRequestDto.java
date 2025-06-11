package ru.bell.javaBellSchoolMay25.entities.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientRequestDto {
    String full_name;
    String passport_number;
    String phone;
}