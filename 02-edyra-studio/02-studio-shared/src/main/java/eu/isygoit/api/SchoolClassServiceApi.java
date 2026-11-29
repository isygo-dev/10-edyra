package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SchoolClassDto;
import eu.isygoit.dto.data.SchoolClassMinDto;

public interface SchoolClassServiceApi extends IMappedCrudApi<Long, SchoolClassMinDto, SchoolClassDto> {
}