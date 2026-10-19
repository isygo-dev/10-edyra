package eu.isygoit.mapper;

import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.model.Service;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ServiceMapper extends EntityMapper<Service, ServiceDto> {
}