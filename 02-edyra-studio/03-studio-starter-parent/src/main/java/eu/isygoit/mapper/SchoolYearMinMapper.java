package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolYearMinDto;
import eu.isygoit.model.SchoolYear;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link SchoolYear}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolYearMinMapper extends EntityMapper<SchoolYear, SchoolYearMinDto> {
}