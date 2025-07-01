package ru.bell.javaBellSchoolMay25.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Payment;
import ru.bell.javaBellSchoolMay25.repositories.PaymentRepository;

@Component
@RequiredArgsConstructor
public class PaymentMessageListener {

    private final PaymentRepository paymentRepository;

    @RabbitListener(queues = "${rabbitmq.queue.payment}")
    public void handlePaymentMessage(Payment payment) {
        Payment saved = paymentRepository.save(payment);
    }

}
