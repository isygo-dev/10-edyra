package eu.isygoit.mapper;

import eu.isygoit.dto.data.TimetableMinDto;
import eu.isygoit.model.TimeTable;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link TimeTable}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface TimetableMinMapper extends EntityMapper<TimeTable, TimetableMinDto> {
}