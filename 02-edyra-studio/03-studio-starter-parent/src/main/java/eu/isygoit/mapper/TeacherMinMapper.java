package eu.isygoit.mapper;

import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.model.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Teacher}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface TeacherMinMapper extends EntityMapper<Teacher, TeacherMinDto> {
}