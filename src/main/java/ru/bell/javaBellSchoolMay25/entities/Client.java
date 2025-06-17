package ru.bell.javaBellSchoolMay25.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.bell.javaBellSchoolMay25.validation.client.ValidPassport;
import ru.bell.javaBellSchoolMay25.validation.client.ValidPhone;

@Entity
@Table(name = "clients")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    @ValidPassport
    private String passportNumber;

    @Column(nullable = false, unique = true)
    @ValidPhone
    private String phone;
}