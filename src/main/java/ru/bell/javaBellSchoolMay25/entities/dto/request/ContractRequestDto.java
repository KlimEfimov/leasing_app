package ru.bell.javaBellSchoolMay25.entities.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.bell.javaBellSchoolMay25.entities.Client;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContractRequestDto {
    private CarRequestDto car;
    private Client client;
    private String leaseTerm;
    private String  initialPayment;
    private String annualRate;
}