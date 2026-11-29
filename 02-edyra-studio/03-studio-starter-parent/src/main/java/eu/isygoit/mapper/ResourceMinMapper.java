package eu.isygoit.mapper;

import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.model.Resource;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ResourceMinMapper extends EntityMapper<Resource, ResourceMinDto> {

}
