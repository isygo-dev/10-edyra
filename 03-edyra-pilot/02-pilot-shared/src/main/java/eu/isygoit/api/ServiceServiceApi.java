package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceMinDto;

public interface ServiceServiceApi extends IMappedCrudApi<Long, ServiceMinDto, ServiceDto> {
}