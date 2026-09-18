package eu.isygoit.mapper;

import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.model.CalendarEvent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link CalendarEvent} ↔ {@link CalendarEventDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CalendarEventMapper extends EntityMapper<CalendarEvent, CalendarEventDto> {
}