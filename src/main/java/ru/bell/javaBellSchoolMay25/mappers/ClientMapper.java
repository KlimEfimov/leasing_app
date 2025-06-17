package ru.bell.javaBellSchoolMay25.mappers;

import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.dto.CarCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.ClientCreateDto;
import ru.bell.javaBellSchoolMay25.entities.dto.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.services.CarService;
import ru.bell.javaBellSchoolMay25.services.ClientService;

import java.math.BigDecimal;

@Component
public class ClientMapper {

    public Client mapToEntity(ClientCreateDto dto) {
        Client client = new Client();
        client.setFullName(dto.fullName());
        client.setPassportNumber(ClientService.formatPassport(dto.passportNumber()));
        client.setPhone(ClientService.formatPhone(dto.phone()));
        return client;
    }

    public ClientResponseDto mapToResponseDto(Client client) {
        return new ClientResponseDto(
                String.valueOf(client.getId()),
                client.getFullName(),
                client.getPassportNumber(),
                client.getPhone()
        );
    }


}
