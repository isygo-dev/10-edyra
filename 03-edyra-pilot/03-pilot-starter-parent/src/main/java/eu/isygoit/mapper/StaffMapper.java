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
 * Nested references ({@code mainSubject}, {@code secondarySubjects},
 * {@code teachingLevels}) are mapped automatically by MapStruct using the
 * registered {@link SubjectMinMapper} and {@link SchoolLevelMinMapper} beans.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StaffMapper extends EntityMapper<Staff, StaffDto> {
}