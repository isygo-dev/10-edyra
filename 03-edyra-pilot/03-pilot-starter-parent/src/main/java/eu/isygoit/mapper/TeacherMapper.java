package eu.isygoit.mapper;

import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.model.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Teacher} ↔ {@link TeacherDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface TeacherMapper extends EntityMapper<Teacher, TeacherDto> {
}