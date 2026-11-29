package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;

public interface CalendarEventServiceApi extends IMappedCrudApi<Long, CalendarEventMinDto, CalendarEventDto> {
}