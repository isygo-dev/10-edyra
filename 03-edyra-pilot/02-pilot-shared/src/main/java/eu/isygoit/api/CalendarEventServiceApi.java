package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.CalendarEventDto;

public interface CalendarEventServiceApi extends IMappedCrudApi<Long, CalendarEventDto, CalendarEventDto> {
}