package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolLevelMinDto;
import eu.isygoit.model.SchoolLevel;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link SchoolLevel}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolLevelMinMapper extends EntityMapper<SchoolLevel, SchoolLevelMinDto> {
}