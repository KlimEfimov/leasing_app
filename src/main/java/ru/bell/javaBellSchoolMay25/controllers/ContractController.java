package ru.bell.javaBellSchoolMay25.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.ValidationResult;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
import ru.bell.javaBellSchoolMay25.services.ContractService;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;

    @PostMapping
    public ResponseEntity<?> addContract(@RequestBody ContractRequestDto contractRequestDto) {
        ValidationResult validationResult = contractService.validateContract(contractRequestDto);
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest().body(validationResult.getErrors());
        }
        ContractResponseDto dto = contractService.createContract(contractRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/active")
    public ResponseEntity<List<ContractResponseDto>> getActiveContracts() {
        return ResponseEntity.ok(contractService.getActiveContracts());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<ContractResponseDto>> getContractsByClientId(@PathVariable("clientId") String clientId) {
        return ResponseEntity.ok(contractService.getContractsByClientId(clientId));
    }

    @PatchMapping("/{number}/close")
    public ResponseEntity<ContractResponseDto> closeContractById(@PathVariable("number") String number) {
        return ResponseEntity.ok(contractService.closeContractById(number));
    }
}