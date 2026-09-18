package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolClassMinDto;
import eu.isygoit.model.SchoolClass;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link SchoolClass}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolClassMinMapper extends EntityMapper<SchoolClass, SchoolClassMinDto> {
}