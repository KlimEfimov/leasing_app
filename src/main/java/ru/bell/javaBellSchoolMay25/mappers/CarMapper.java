package ru.bell.javaBellSchoolMay25.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.bell.javaBellSchoolMay25.entities.Car;
import ru.bell.javaBellSchoolMay25.entities.dto.request.CarRequestDto;
import ru.bell.javaBellSchoolMay25.entities.dto.response.CarResponseDto;

@Mapper(componentModel = "spring")
public interface CarMapper {

    @Mapping(source = "status.description", target = "status")
    CarResponseDto carToCarResponseDto(Car car);

    @Mapping(target = "status", ignore = true)
    Car carRequestDtoToCar(CarRequestDto dto);
}
