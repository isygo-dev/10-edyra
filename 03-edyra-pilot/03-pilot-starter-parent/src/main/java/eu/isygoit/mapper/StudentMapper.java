package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Student} ↔ {@link StudentDto}.
 * <p>
 * Mirrors {@link InstitutionMapper} for consistency across the pilot domain.
 * <p>
 * Nested references ({@code parents}, {@code levels}, {@code classes},
 * {@code additionalFiles}) are mapped automatically by MapStruct using the
 * registered {@link StudentParentLinkMapper},
 * {@link SchoolLevelMinMapper}, {@link SchoolClassMinMapper}, and
 * {@link StudentLinkedFileMapper} beans.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentMapper extends EntityMapper<Student, StudentDto> {
}