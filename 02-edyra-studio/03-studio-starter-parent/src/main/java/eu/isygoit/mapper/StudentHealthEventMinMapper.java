package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.model.StudentHealthEvent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentHealthEventMinMapper extends EntityMapper<StudentHealthEvent, StudentHealthEventMinDto> {
}
