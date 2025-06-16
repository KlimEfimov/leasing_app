package ru.bell.javaBellSchoolMay25.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.javaBellSchoolMay25.entities.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
