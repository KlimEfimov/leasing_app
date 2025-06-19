package ru.bell.javaBellSchoolMay25.сontrollers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentRegisterDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.PaymentResponseDto;
import ru.bell.javaBellSchoolMay25.services.PaymentService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponseDto> registerPayment(@RequestBody PaymentRegisterDto paymentRegisterDto) {
        return ResponseEntity.ok(paymentService.registerPayment(paymentRegisterDto));
    }

    @GetMapping("contract/{number}")
    public ResponseEntity<List<PaymentResponseDto>> getByContractId(@PathVariable String number) {
        if (!number.matches(Constants.POSITIVE_INT)) return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        return ResponseEntity.ok(paymentService.getByContractId(Long.parseLong(number)));
    }
}
