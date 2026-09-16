package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;

public interface ResourceServiceApi extends IMappedCrudApi<Long, ResourceMinDto, ResourceDto> {

}
