package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.dto.data.TimetableSlotMinDto;

public interface TimeTableSlotServiceApi extends IMappedCrudApi<Long, TimetableSlotMinDto, TimetableSlotDto> {
}