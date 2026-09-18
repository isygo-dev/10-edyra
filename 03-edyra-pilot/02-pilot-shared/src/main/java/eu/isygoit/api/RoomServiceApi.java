package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;

public interface RoomServiceApi extends IMappedCrudApi<Long, RoomMinDto, RoomDto> {
}