package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableMinDto;

public interface TimeTableServiceApi extends IMappedCrudApi<Long, TimetableMinDto, TimetableDto> {
}