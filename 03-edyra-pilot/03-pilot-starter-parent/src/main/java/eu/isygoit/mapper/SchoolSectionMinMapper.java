package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolSectionMinDto;
import eu.isygoit.model.SchoolSection;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link SchoolSection}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolSectionMinMapper extends EntityMapper<SchoolSection, SchoolSectionMinDto> {
}