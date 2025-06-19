package ru.bell.javaBellSchoolMay25.validation.payment;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.entities.ContractStatus;
import ru.bell.javaBellSchoolMay25.entities.Payment;
import ru.bell.javaBellSchoolMay25.entities.PaymentStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentRegisterDto;
import ru.bell.javaBellSchoolMay25.exceptions.InconsistentDataException;
import ru.bell.javaBellSchoolMay25.repositories.ContractRepository;
import ru.bell.javaBellSchoolMay25.repositories.PaymentRepository;
import ru.bell.javaBellSchoolMay25.services.ContractService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PaymentRegisterValidator {

    private final PaymentRepository paymentRepository;
    private final ContractService contractService;
    private final ContractRepository contractRepository;

    public void validate(PaymentRegisterDto paymentRegisterDto) {
        if (!paymentRegisterDto.contractId().matches(Constants.POSITIVE_INT)) throw new IllegalArgumentException("Contract id must be a number");
        String formattedAmount = ContractService.formatBigDecimal(paymentRegisterDto.amount());
        if (!formattedAmount.matches(Constants.POSITIVE_BIGDECIMAL)) throw new IllegalArgumentException("Amount must be a number");
        Contract contract = contractRepository.findById(Long.parseLong(paymentRegisterDto.contractId())).orElseThrow();
        if (contract.getStatus() == ContractStatus.CLOSED) throw new IllegalStateException("Contract has already been closed");
        List<Payment> paymentList = paymentRepository.findAllByContract_ContractNumber(Long.parseLong(paymentRegisterDto.contractId()));
        if (paymentList.isEmpty()) throw new InconsistentDataException("Something went wrong");
        List<Payment> unpaid = paymentList.stream().filter(payment -> payment.getStatus() == PaymentStatus.NOT_PAID).toList();
        if (unpaid.isEmpty()) throw new InconsistentDataException("All payments have been paid");
        BigDecimal inputAmount = new BigDecimal(formattedAmount);
        BigDecimal requiredAmount = paymentList.getFirst().getAmount();
        if (inputAmount.compareTo(requiredAmount) != 0) throw new IllegalArgumentException("Amount must be equal to required amount");
    }

}
