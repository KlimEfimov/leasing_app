package ru.bell.javaBellSchoolMay25.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.SaveResponseDto;
import ru.bell.javaBellSchoolMay25.services.ContractService;
import ru.bell.javaBellSchoolMay25.services.PaymentService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;
    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SaveResponseDto> create(@RequestBody @Valid ContractCreateDto contractCreateDto) {
        contractService.save(contractCreateDto);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new SaveResponseDto("New contract is accepted for processing"));
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ContractResponseDto>> getAllActive() {
        return ResponseEntity.ok(contractService.getAllActive());
    }

    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ContractResponseDto>> getAllByClientId(@PathVariable("clientId") String clientId) {
        if (!clientId.matches(Constants.POSITIVE_INT)) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        return ResponseEntity.ok(contractService.getByClientId(Long.parseLong(clientId)));
    }

    @PatchMapping("/{number}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContractResponseDto> closeById(@PathVariable("number") String number) {
        if (!number.matches(Constants.POSITIVE_INT)) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        return ResponseEntity.ok(contractService.closeContractById(Long.parseLong(number)));
    }
}
