package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Student} ↔ {@link StudentMinDto}.
 * <p>
 * Used when a lightweight student reference is needed (e.g. inside
 * enrollment, assignment, or grade DTOs).
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentMinMapper extends EntityMapper<Student, StudentMinDto> {
}