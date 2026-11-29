package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SchoolLevelDto;
import eu.isygoit.dto.data.SchoolLevelMinDto;

public interface SchoolLevelServiceApi extends IMappedCrudApi<Long, SchoolLevelMinDto, SchoolLevelDto> {
}