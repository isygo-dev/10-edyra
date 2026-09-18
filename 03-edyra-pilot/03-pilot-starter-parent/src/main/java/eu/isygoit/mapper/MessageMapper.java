package eu.isygoit.mapper;

import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.model.Message;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Message} ↔ {@link MessageDto}.
 * <p>
 * Nested receipts are mapped via {@link ReceiptMapper}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface MessageMapper extends EntityMapper<Message, MessageDto> {
}