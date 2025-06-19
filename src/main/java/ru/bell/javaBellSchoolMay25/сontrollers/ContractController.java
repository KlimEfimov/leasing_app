package ru.bell.javaBellSchoolMay25.сontrollers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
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
    public ResponseEntity<ContractResponseDto> create(@RequestBody @Valid ContractCreateDto contractCreateDto) {
        ContractResponseDto responseDto = contractService.save(contractCreateDto);
        paymentService.generatePayments(responseDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping("/active")
    public ResponseEntity<List<ContractResponseDto>> getAllActive() {
        return ResponseEntity.ok(contractService.getAllActive());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<ContractResponseDto>> getAllByClientId(@PathVariable("clientId") String clientId) {
        if (!clientId.matches(Constants.POSITIVE_INT)) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        return ResponseEntity.ok(contractService.getByClientId(Long.parseLong(clientId)));
    }

    @PatchMapping("/{number}/close")
    public ResponseEntity<ContractResponseDto> closeById(@PathVariable("number") String number) {
        if (!number.matches(Constants.POSITIVE_INT)) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        return ResponseEntity.ok(contractService.closeContractById(Long.parseLong(number)));
    }
}
