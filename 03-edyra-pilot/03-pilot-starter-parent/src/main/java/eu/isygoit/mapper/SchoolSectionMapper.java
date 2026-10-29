package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolSection;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link SchoolSection} ↔ {@link SchoolSectionDto}.
 * <p>
 * The write-side fields {@code schoolLevel} / {@code schoolYear} (String
 * business codes) are mapped one-to-one. The read-only references
 * {@code schoolLevelRef} / {@code schoolYearRef} are mapped by MapStruct
 * using the registered {@link SchoolLevelMapper} and
 * {@link SchoolYearMapper} beans.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolSectionMapper extends EntityMapper<SchoolSection, SchoolSectionDto> {
}