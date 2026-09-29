package eu.isygoit.mapper;

import eu.isygoit.dto.data.MessageMinDto;
import eu.isygoit.model.Message;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Message} — used in list / lookup
 * endpoints. See {@link MessageMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface MessageMinMapper extends EntityMapper<Message, MessageMinDto> {
}
