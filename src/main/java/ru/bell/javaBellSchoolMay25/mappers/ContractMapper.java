package ru.bell.javaBellSchoolMay25.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.LeasingContract;
import ru.bell.javaBellSchoolMay25.entities.dto.request.ContractRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.ContractResponseDto;

@Mapper(componentModel = "spring")
public interface ContractMapper {

    @Mapping(target = "id", ignore = true)
    LeasingContract contractRequestDtoToContract(ContractRequestDto contractRequestDto);

    @Mapping(source = "status.description", target = "status")
    @Mapping(source = "contract.car", target = "car", qualifiedByName = "mapCarToDto")
    ContractResponseDto contractToContractResponseDto(LeasingContract contract);

    @Named("mapCarToDto")
    default CarResponseDto mapCarToDto(Car car) {
        return new CarResponseDto(
                car.getVin(),
                car.getBrand(),
                car.getModel(),
                car.getManufacture_year(),
                car.getPrice(),
                car.getStatus().getDescription() // Явно берём description
        );
    }
}
