package ru.bell.javaBellSchoolMay25.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.ValidationResult;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ClientRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ClientResponseDto;
import ru.bell.javaBellSchoolMay25.mappers.ClientMapper;
import ru.bell.javaBellSchoolMay25.repositories.ClientRepository;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public List<ClientResponseDto> getAllClients() {
        return clientRepository.findAll().stream()
                .map(clientMapper::clientToClientResponseDto)
                .collect(Collectors.toList());
    }

    public boolean isAttributeValid(String attribute) {
        return List.of("id", "full_name", "passport_number", "phone").contains(attribute);
    }

    public boolean isValueValid(String attribute, String value) {
        switch (attribute) {
            case "id" -> {
                return isIdValid(value);
            }
            case "full_name" -> {
                return true;
            }
            case "passport_number" -> {
                return isPassportValid(value);
            }
            case "phone" -> {
                return isPhoneValid(value);
            }
            default -> {
                return false;
            }
        }
    }

    public List<ClientResponseDto> searchClients(String attribute, String value) {
        switch (attribute) {
            case "id" -> {
                return clientRepository.findById(castId(value))
                        .stream()
                        .map(clientMapper::clientToClientResponseDto)
                        .collect(Collectors.toList());
            }
            case "full_name" -> {
                return clientRepository.findByName(value)
                        .stream()
                        .map(clientMapper::clientToClientResponseDto)
                        .collect(Collectors.toList());
            }
            case "passport_number" -> {
                return clientRepository.findByPassport(preparePassport(value))
                        .stream()
                        .map(clientMapper::clientToClientResponseDto)
                        .collect(Collectors.toList());
            }
            case "phone" -> {
                return clientRepository.findByPhone(preparePhone(value))
                        .stream()
                        .map(clientMapper::clientToClientResponseDto)
                        .collect(Collectors.toList());
            }
            default -> {
                return List.of();
            }
        }
    }

    private boolean isIdValid(String id) {
        return id.matches(Constants.POSITIVE_INT);
    }

    private long castId(String id) {
        return Long.parseLong(id);
    }

    public boolean isPassportValid(String passport) {
        return preparePassport(passport).matches(Constants.PASSPORT_REGEX);
    }

    private boolean isPassportUnique(String passport) {
        return !clientRepository.findPassport(passport.replaceAll(" ", ""));
    }

    public boolean isPhoneValid(String phone) {
        return preparePhone(phone).matches(Constants.PHONE_REGEX);
    }

    private boolean isPhoneUnique(String phone) {
        return !clientRepository.findPhone(phone.replaceAll(" ", "").replaceAll("[()]", ""));
    }

    public ValidationResult validateClient(ClientRequestDto clientRequestDto) {
        ValidationResult result = new ValidationResult();
        if (!isPassportValid(clientRequestDto.getPassport_number())) result.addError("passport", "Некорректный паспорт.");
        if (!isPassportUnique(clientRequestDto.getPassport_number())) result.addError("passport", "Клиент с таким паспортом уже сохранен в БД.");
        if (!isPhoneValid(clientRequestDto.getPhone())) result.addError("phone", "Некорректный номер телефона.");
        if (!isPhoneUnique(clientRequestDto.getPhone())) result.addError("phone", "Клиент с таким номером уже сохранен в БД.");
        return result;
    }

    public ValidationResult validateClientForContract(Client client) {
        ValidationResult result = validateClient(clientMapper.clientToClientRequestDto(client));
        List<Client> controlClientList = clientRepository.findById(client.getId());
        if (controlClientList == null ||controlClientList.isEmpty()) result.addError("client", "Клиента с таким ID не существует.");
        Client controlClient = controlClientList.getFirst();
        if (!client.equals(controlClient)) result.addError("client", "Для клиента с ID " + client.getId() + " указаны неверные данные.");
        return result;
    }

    public ClientResponseDto createClient(ClientRequestDto clientRequestDto) {
        Client client = clientMapper.clientRequestDtoToClient(clientRequestDto);
        client.setPassport_number(preparePassport(client.getPassport_number()));
        client.setPhone(preparePhone(client.getPhone()));
        return clientMapper.clientToClientResponseDto(clientRepository.saveClient(client));
    }

    private String preparePassport(String passport) {
        return passport.replaceAll(" ", "");
    }

    private String preparePhone(String phone) {
        return phone.replaceAll(" ", "").replaceAll("[()-]", "");
    }

    public boolean isClientEqualClientResponseDto(Client client, ClientResponseDto control) {
        boolean isEqual = true;
        if (client.getId() != control.getId()) isEqual = false;
        if (!client.getFull_name().equals(control.getFull_name())) isEqual = false;
        if (!client.getPassport_number().equals(control.getPassport_number())) isEqual = false;
        if (!client.getPhone().equals(control.getPhone())) isEqual = false;
        return isEqual;
    }
}
