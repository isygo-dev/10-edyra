package eu.isygoit.mapper;

import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.model.Staff;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Staff} ↔ {@link StaffDto}.
 * <p>
 * Mirrors {@link InstitutionMapper} for consistency across the pilot domain.
 * <p>
 * Nested references are mapped automatically by MapStruct using:
 * <ul>
 *     <li>{@link SubjectMapper} — for {@code mainSubjectRef} and
 *         {@code secondarySubjects};</li>
 *     <li>{@link SchoolLevelMapper} — for {@code teachingLevels};</li>
 *     <li>{@link StaffLinkedFileMapper} — for {@code additionalFiles}.</li>
 * </ul>
 * The write-side field {@code mainSubject} (String) is mapped one-to-one
 * without any custom mapping.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StaffMapper extends EntityMapper<Staff, StaffDto> {
}