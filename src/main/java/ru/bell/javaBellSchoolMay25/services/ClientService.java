package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ClientCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.ClientMapper;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;
import ru.bell.javaBellSchoolMay25.validation.client.ClientCreateValidator;
import ru.bell.javaBellSchoolMay25.validation.client.ClientSearchValidator;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientSearchValidator clientSearchValidator;
    private final ClientCreateValidator clientCreateValidator;
    private final ClientMapper clientMapper;
    private final AmqpTemplate amqpTemplate;

    @Value("${spring.rabbitmq.template.exchange}")
    private final String exchangeName;
    @Value("${rabbitmq.routing-key.client}")
    private final String clientRoutingKey;

    public List<ClientResponseDto> getAll() {
        return clientRepository.findAll().stream().map(clientMapper::mapToResponseDto).toList();
    }

    public List<ClientResponseDto> search(String attribute, String value) {
        clientSearchValidator.validateAttribute(attribute);
        clientSearchValidator.validateValue(attribute, value);

        return switch (attribute.toLowerCase()) {
            case "id" -> clientRepository
                    .findById(Long.parseLong(value))
                    .stream()
                    .map(clientMapper::mapToResponseDto)
                    .toList();
            case "fullname" -> clientRepository
                    .findByFullNameContainingIgnoreCase(value)
                    .stream()
                    .map(clientMapper::mapToResponseDto)
                    .toList();
            case "passportnumber" -> clientRepository
                    .findByPassportNumberContainingIgnoreCase(formatPassport(value))
                    .stream()
                    .map(clientMapper::mapToResponseDto)
                    .toList();
            case "phone" -> clientRepository
                    .findByPhoneContainingIgnoreCase(formatPhone(value))
                    .stream()
                    .map(clientMapper::mapToResponseDto)
                    .toList();
            default -> throw new IllegalArgumentException("Unsupported search attribute: " + attribute);
        };
    }

//    public ClientResponseDto save(ClientCreateDto clientCreateDto) {
//        Client client = clientMapper.mapToEntity(clientCreateDto);
//        clientCreateValidator.validateForCreate(client);
//        return clientMapper.mapToResponseDto(clientRepository.save(client));
//    }

    public void save(ClientCreateDto clientCreateDto) {
        Client client = clientMapper.mapToEntity(clientCreateDto);
        clientCreateValidator.validateForCreate(client);
        amqpTemplate.convertAndSend(exchangeName, clientRoutingKey, client);
    }

    public static String formatPassport(String passport) {
        return passport.replaceAll(" ", "");
    }

    public static String formatPhone(String phone) {
        return formatPassport(phone).replaceAll("[()-]", "");
    }

}
