package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.dto.data.RecipientGroupMinDto;

public interface RecipientGroupServiceApi extends IMappedCrudApi<Long, RecipientGroupMinDto, RecipientGroupDto> {
}