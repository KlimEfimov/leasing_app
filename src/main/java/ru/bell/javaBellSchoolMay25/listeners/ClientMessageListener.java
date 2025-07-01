package ru.bell.javaBellSchoolMay25.listeners;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;

@Component
@RequiredArgsConstructor
public class ClientMessageListener {

    private final ClientRepository clientRepository;

    @RabbitListener(queues = "${rabbitmq.queue.client}")
    public void handleClientMessage(Client client) {
        clientRepository.save(client);
    }

}
