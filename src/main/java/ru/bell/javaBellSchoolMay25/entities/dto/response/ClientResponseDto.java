package ru.bell.javaBellSchoolMay25.entities.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientResponseDto {
    long id;
    String full_name;
    String passport_number;
    String phone;
}
