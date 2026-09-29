package eu.isygoit.mapper;

import eu.isygoit.dto.data.ReceiptMinDto;
import eu.isygoit.model.Receipt;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Receipt} — used in list / lookup
 * endpoints. See {@link ReceiptMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ReceiptMinMapper extends EntityMapper<Receipt, ReceiptMinDto> {
}
