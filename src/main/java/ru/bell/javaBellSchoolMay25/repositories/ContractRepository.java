package ru.bell.javaBellSchoolMay25.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.javaBellSchoolMay25.entities.Contract;

public interface ContractRepository extends JpaRepository<Contract, Long> {
}
