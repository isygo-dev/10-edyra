package eu.isygoit.mapper;

import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.model.Room;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Room} ↔ {@link RoomDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RoomMapper extends EntityMapper<Room, RoomDto> {
}