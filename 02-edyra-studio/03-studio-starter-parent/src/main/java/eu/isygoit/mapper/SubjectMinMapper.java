package eu.isygoit.mapper;

import eu.isygoit.dto.data.SubjectMinDto;
import eu.isygoit.model.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Subject} — used inside
 * {@code TeacherDto.mainSubjectRef} and {@code TeacherDto.secondarySubjects}
 * when a compact reference is preferable to the full Dto.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SubjectMinMapper extends EntityMapper<Subject, SubjectMinDto> {
}