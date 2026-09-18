package eu.isygoit.mapper;

import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.model.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Subject} ↔ {@link SubjectDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SubjectMapper extends EntityMapper<Subject, SubjectDto> {
}