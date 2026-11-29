package eu.isygoit.mapper;

import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.model.Room;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Room}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RoomMinMapper extends EntityMapper<Room, RoomMinDto> {
}