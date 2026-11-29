package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.model.SchoolLevel;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolLevelMapper extends EntityMapper<SchoolLevel, SchoolLevelDto> {

}
