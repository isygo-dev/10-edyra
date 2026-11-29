package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SchoolSiteDto;
import eu.isygoit.dto.data.SchoolSiteMinDto;

public interface SchoolSiteServiceApi extends IMappedCrudApi<Long, SchoolSiteMinDto, SchoolSiteDto> {
}
