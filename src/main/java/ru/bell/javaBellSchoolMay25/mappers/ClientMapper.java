package ru.bell.javaBellSchoolMay25.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.bell.javaBellSchoolMay25.entities.Client;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ClientRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ClientResponseDto;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientResponseDto clientToClientResponseDto(Client client);

    ClientRequestDto clientToClientRequestDto(Client client);

    @Mapping(target = "id", ignore = true)
    Client clientRequestDtoToClient(ClientRequestDto dto);
}
