package ru.bell.javaBellSchoolMay25.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.entities.ContractStatus;

import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    List<Contract> findAllByStatus(ContractStatus status);

    List<Contract> findAllByClient_Id(Long clientId);
}
