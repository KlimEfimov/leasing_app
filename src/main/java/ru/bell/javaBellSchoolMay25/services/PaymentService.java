package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.*;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentRegisterDto;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentSaveDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.PaymentResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.PaymentMapper;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.repositories.ContractRepository;
import ru.bell.javaBellSchoolMay25.repositories.PaymentRepository;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ContractRepository contractRepository;
    private final PaymentMapper paymentMapper;

    public ValidationResult validatePayment(PaymentRegisterDto paymentRegisterDto) {
        ValidationResult result = new ValidationResult();
        if (!paymentRegisterDto.getContractId().matches(Constants.POSITIVE_INT)) {
            result.addError("contract_id", "Номер контракта должен быть числом.");
            return result;
        }
        if (!ContractService.formatBDInput(paymentRegisterDto.getAmount()).matches(Constants.POSITIVE_BIGDECIMAL)) {
            result.addError("amount", "Некорректная сумма платежа.");
            return result;
        }
        String contractId = ContractService.generateFileName(Long.parseLong(paymentRegisterDto.getContractId()));
        List<String> contractIds = contractRepository.loadContractsNames();
        if (!contractIds.contains(contractId + ".json")) {
            result.addError("contract_id", "Номер контракта не найден.");
            return result;
        }
        LeasingContract leasingContract = contractRepository.findContractById(contractId);
        if (leasingContract.getStatus() == ContractStatus.CLOSED) {
            result.addError("contract", "Все платежи по договору произведены.");
            return result;
        }
        BigDecimal amount = new BigDecimal(formatAmount(paymentRegisterDto.getAmount()));
        BigDecimal requiredAmount = paymentRepository.findAllByContractID(contractId).getFirst().getAmount();
        if (amount.compareTo(requiredAmount) != 0) result.addError("amount", "Внесите необходимую сумму.");
        return result;
    }

    public PaymentResponseDto registerPayment(PaymentRegisterDto paymentRegisterDto) {
        paymentRegisterDto.setAmount(formatAmount(paymentRegisterDto.getAmount()));
        Payment payment = paymentRepository.registerPayment(paymentRegisterDto);
        if (payment != null) return paymentMapper.paymentToPaymentResponseDto(payment);
        return new PaymentResponseDto();
    }

    public List<PaymentResponseDto> getByContractId(String contractId) {
        if (!contractId.matches(Constants.POSITIVE_INT)) return List.of();
        String formattedId = formatContractId(contractId);
        List<Payment> payments = paymentRepository.findAllByContractID(formattedId).stream().sorted().toList();
        List<PaymentResponseDto> paymentResponseDtos = new ArrayList<>();
        for (Payment payment : payments) {
            paymentResponseDtos.add(paymentMapper.paymentToPaymentResponseDto(payment));
        }
        return paymentResponseDtos;
    }

    public static String formatContractId(String contractId) {
        String formattedId;
        if (contractId.length() < 5) {
            long id = Long.parseLong(contractId);
            formattedId = ContractService.generateFileName(id);
        } else formattedId = contractId;
        return formattedId;
    }

    public static String formatAmount(String amount) {
        return amount.replaceAll(" ", "").replaceAll(",", ".");
    }

    public List<Payment> generatePayments(LeasingContract contract) {
        BigDecimal carPrice = contract.getCar().getPrice();
        BigDecimal loanAmount = carPrice.subtract(contract.getInitialPayment());
        BigDecimal monthlyRate = contract.getAnnualRate()
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal pow = onePlusRate.pow(contract.getLeaseTerm());
        BigDecimal numerator = monthlyRate.multiply(pow);
        BigDecimal denominator = pow.subtract(BigDecimal.ONE);
        BigDecimal monthlyPayment = loanAmount
                .multiply(numerator)
                .divide(denominator, 2, RoundingMode.HALF_UP);
        String contractID = ContractService.generateFileName(contract.getId());
        for (int i = 0; i < contract.getLeaseTerm(); i++) {
            paymentRepository.savePayment(new PaymentSaveDto(contractID, monthlyPayment, PaymentStatus.NOT_PAID.getDescription()));
        }
        return paymentRepository.findAllByContractID(contractID);
    }
}
