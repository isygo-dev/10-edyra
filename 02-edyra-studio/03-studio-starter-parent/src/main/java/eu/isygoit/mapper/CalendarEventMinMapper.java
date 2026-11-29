package eu.isygoit.mapper;

import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.model.CalendarEvent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link CalendarEvent} — used in list /
 * lookup endpoints. See {@link CalendarEventMapper} for the detail
 * projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CalendarEventMinMapper extends EntityMapper<CalendarEvent, CalendarEventMinDto> {
}
