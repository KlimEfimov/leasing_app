package ru.bell.javaBellSchoolMay25.validation.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.exceptions.DuplicatePassportException;
import ru.bell.javaBellSchoolMay25.exceptions.DuplicatePhoneException;
import ru.bell.javaBellSchoolMay25.exceptions.DuplicateVinException;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;
import ru.bell.javaBellSchoolMay25.services.ClientService;

@Component
@RequiredArgsConstructor
public class ClientCreateValidator {

    private final ClientRepository clientRepository;

    public void validateForCreate(Client client) {
        System.out.println("This is car create validator");
        if (clientRepository.existsByPassportNumber(ClientService.formatPassport(client.getPassportNumber()))) {
            throw new DuplicatePassportException(client.getPassportNumber());
        }
        if (clientRepository.existsByPhone(ClientService.formatPhone(client.getPhone()))) {
            throw new DuplicatePhoneException(client.getPhone());
        }
    }

}
