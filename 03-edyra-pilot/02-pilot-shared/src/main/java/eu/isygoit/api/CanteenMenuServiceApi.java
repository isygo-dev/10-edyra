package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;

public interface CanteenMenuServiceApi extends IMappedCrudApi<Long, CanteenMenuMinDto, CanteenMenuDto> {
}
