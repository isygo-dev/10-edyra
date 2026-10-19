package eu.isygoit.mapper;

import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.model.Service;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ServiceMinMapper extends EntityMapper<Service, ServiceMinDto> {
}