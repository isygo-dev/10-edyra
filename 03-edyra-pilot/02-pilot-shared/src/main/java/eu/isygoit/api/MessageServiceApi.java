package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.MessageDto;

public interface MessageServiceApi extends IMappedCrudApi<Long, MessageDto, MessageDto> {
}