package ru.bell.javaBellSchoolMay25.entities;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@EqualsAndHashCode
public class Client {
    long id;
    String full_name;
    String passport_number;
    String phone;
}
