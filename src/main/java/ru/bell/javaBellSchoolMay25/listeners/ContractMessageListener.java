package ru.bell.javaBellSchoolMay25.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Contract;
import ru.bell.javaBellSchoolMay25.mappers.ContractMapper;
import ru.bell.javaBellSchoolMay25.repositories.ContractFileRepository;
import ru.bell.javaBellSchoolMay25.repositories.ContractRepository;
import ru.bell.javaBellSchoolMay25.services.ContractService;
import ru.bell.javaBellSchoolMay25.services.PaymentService;

@Component
@RequiredArgsConstructor
public class ContractMessageListener {

    private final ContractRepository contractRepository;
    private final ContractFileRepository contractFileRepository;
    private final PaymentService paymentService;
    private final ContractMapper contractMapper;

    @RabbitListener(queues = "${rabbitmq.queue.contract}")
    public void handleContractMessage(Contract contract) {
        Contract saved = contractRepository.save(contract);
        contractFileRepository.save(contract);
        paymentService.generatePayments(contractMapper.mapToResponseDto(saved, ContractService.calculateMonthlyPayment(saved)));
    }

}
