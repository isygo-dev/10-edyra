package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SchoolSectionDto;
import eu.isygoit.dto.data.SchoolSectionMinDto;

public interface SchoolSectionServiceApi extends IMappedCrudApi<Long, SchoolSectionMinDto, SchoolSectionDto> {
}