package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.MessageMinDto;

public interface MessageServiceApi extends IMappedCrudApi<Long, MessageMinDto, MessageDto> {
}