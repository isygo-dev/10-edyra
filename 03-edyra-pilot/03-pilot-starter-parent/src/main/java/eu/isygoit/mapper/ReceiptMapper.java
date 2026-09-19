package eu.isygoit.mapper;

import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.ReceiptDto;
import eu.isygoit.model.Receipt;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Receipt} ↔ {@code MessageDto.ReceiptDto}.
 * <p>
 * The {@code message} write-side field is a {@code Long} on both sides
 * (parent {@code Message} is not codifiable) — mapped one-to-one.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ReceiptMapper extends EntityMapper<Receipt, ReceiptDto> {
}