package eu.isygoit.mapper;

import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.model.Staff;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Staff} ↔ {@link StaffDto}.
 * <p>
 * Mirrors {@link InstitutionMapper} for consistency across the studio domain.
 * <p>
 * Nested references are mapped automatically by MapStruct using:
 * <ul>
 *     <li>{@link StaffLinkedFileMapper} — for {@code additionalFiles}.</li>
 * </ul>
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StaffMapper extends EntityMapper<Staff, StaffDto> {
}