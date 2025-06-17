package ru.bell.javaBellSchoolMay25.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.dto.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.ClientCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.CarMapper;
import ru.bell.javaBellSchoolMay25.mappers.ClientMapper;
import ru.bell.javaBellSchoolMay25.repositories.CarRepository;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;
import ru.bell.javaBellSchoolMay25.validation.car.CarCreateValidator;
import ru.bell.javaBellSchoolMay25.validation.car.CarSearchValidator;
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

    public List<ClientResponseDto> getAll() {
        return clientRepository.findAll().stream().map(clientMapper::mapToResponseDto).toList();
    }

    public List<ClientResponseDto> search(String attribute, String value) {
        System.out.println("attribute: " + attribute);
        System.out.println("value: " + value);
        clientSearchValidator.validateAttribute(attribute);
        System.out.println("Attribute Validation complete");
        clientSearchValidator.validateValue(attribute, value);
        System.out.println("Validation complete");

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

    public ClientResponseDto save(ClientCreateDto clientCreateDto) {
        Client client = clientMapper.mapToEntity(clientCreateDto);
        clientCreateValidator.validateForCreate(client);
        return clientMapper.mapToResponseDto(clientRepository.save(client));
    }

    public static String formatPassport(String passport) {
        return passport.replaceAll(" ", "");
    }

    public static String formatPhone(String phone) {
        return formatPassport(phone).replaceAll("[()-]", "");
    }

}
