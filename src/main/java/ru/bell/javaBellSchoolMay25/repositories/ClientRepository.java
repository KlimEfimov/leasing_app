package ru.bell.javaBellSchoolMay25.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.javaBellSchoolMay25.entities.Client;

import java.util.Collection;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Collection<Client> findByFullNameContainingIgnoreCase(String value);

    Collection<Client> findByPassportNumberContainingIgnoreCase(String passportNumber);

    Collection<Client> findByPhoneContainingIgnoreCase(String value);

    boolean existsByPassportNumber(String passportNumber);

    boolean existsByPhone(String phone);
}
