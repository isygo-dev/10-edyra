package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.dto.data.SchoolYearMinDto;

public interface SchoolYearServiceApi extends IMappedCrudApi<Long, SchoolYearMinDto, SchoolYearDto> {
}