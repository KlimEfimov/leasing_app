package ru.bell.javaBellSchoolMay25.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.ValidationResult;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentRegisterDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.PaymentResponseDto;
import ru.bell.javaBellSchoolMay25.services.ContractService;
import ru.bell.javaBellSchoolMay25.services.PaymentService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final ContractService contractService;

    @PostMapping
    public ResponseEntity<?> registerPayment(@RequestBody PaymentRegisterDto paymentRegisterDto) {
        ValidationResult validationResult = paymentService.validatePayment(paymentRegisterDto);
        if (!validationResult.isValid()) {
            return ResponseEntity.badRequest().body(validationResult.getErrors());
        }
        PaymentResponseDto dto = paymentService.registerPayment(paymentRegisterDto);
        if (dto.getStatus() == null) contractService.closeContractById(paymentRegisterDto.getContractId());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(dto);
    }

    @GetMapping("contract/{number}")
    public ResponseEntity<List<PaymentResponseDto>> getByContractId(@PathVariable String number) {
        return ResponseEntity.ok(paymentService.getByContractId(number));

    }

    @GetMapping("/clear")
    public int clearPayments() {
        return paymentService.clearPayments();
    }
}