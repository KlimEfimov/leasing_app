package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.entities.Payment;
import ru.bell.javaBellSchoolMay25.entities.PaymentStatus;
import ru.bell.javaBellSchoolMay25.entities.dto.request.PaymentRegisterDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.PaymentResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.ContractMapper;
import ru.bell.javaBellSchoolMay25.mappers.PaymentMapper;
import ru.bell.javaBellSchoolMay25.repositories.PaymentRepository;
import ru.bell.javaBellSchoolMay25.validation.payment.PaymentRegisterValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ContractMapper contractMapper;
    private final PaymentRegisterValidator paymentRegisterValidator;
    private final ContractService contractService;
    private final PaymentMapper paymentMapper;

    public void generatePayments(ContractResponseDto contractResponseDto) {
        int term = Integer.parseInt(contractResponseDto.leaseTermMonths());
        Contract contract = contractMapper.mapToEntity(contractResponseDto);
        BigDecimal amount = ContractService.calculateInitialPayment(contract);
        for (int i = 0; i < term; i++) {
            Payment payment = new Payment();
            payment.setContract(contract);
            payment.setAmount(amount);
            payment.setStatus(PaymentStatus.NOT_PAID);
            paymentRepository.save(payment);
        }
    }

    public PaymentResponseDto registerPayment(PaymentRegisterDto paymentRegisterDto) {
        paymentRegisterValidator.validate(paymentRegisterDto);
        Long id = Long.parseLong(paymentRegisterDto.contractId());
        List<Payment> payments = paymentRepository.findAllByContract_ContractNumber(id).stream().sorted().collect(Collectors.toList());
        Payment firstUnpaidPayment = findFirstUnpaid(payments);
        firstUnpaidPayment.setStatus(PaymentStatus.PAID);
        Payment saved = paymentRepository.save(firstUnpaidPayment);
        payments = paymentRepository.findAllByContract_ContractNumber(id).stream().sorted().collect(Collectors.toList());
        firstUnpaidPayment = findFirstUnpaid(payments);
        if (firstUnpaidPayment == null) {
            contractService.closeContractById(id);
        }
        return paymentMapper.mapToResponseDto(saved);
    }

    public List<PaymentResponseDto> getByContractId(Long contractId) {
        List<Payment> payments = paymentRepository.findAllByContract_ContractNumber(contractId).stream().sorted().toList();
        return paymentRepository.findAllByContract_ContractNumber(contractId).stream().map(paymentMapper::mapToResponseDto).toList();
    }

    private Payment findFirstUnpaid(List<Payment> payments) {
        return payments.stream().filter(p -> p.getStatus() == PaymentStatus.NOT_PAID).findFirst().orElse(null);
    }
}
