package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.model.StudentHealthEvent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentHealthEventMapper extends EntityMapper<StudentHealthEvent, StudentHealthEventDto> {
}
