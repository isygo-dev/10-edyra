package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.model.Student;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Student} ↔ {@link StudentDto}.
 * <p>
 * Mirrors {@link InstitutionMapper} for consistency across the studio domain.
 * <p>
 * Nested references are mapped automatically by MapStruct using:
 * <ul>
 *     <li>{@link StudentParentLinkMapper} — for {@code parents};</li>
 *     <li>{@link SchoolLevelMapper} — for {@code levels};</li>
 *     <li>{@link SchoolClassMapper} — for {@code classes};</li>
 *     <li>{@link StudentLinkedFileMapper} — for {@code additionalFiles}.</li>
 * </ul>
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentMapper extends EntityMapper<Student, StudentDto> {
}