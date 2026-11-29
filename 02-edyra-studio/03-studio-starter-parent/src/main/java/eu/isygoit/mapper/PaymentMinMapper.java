package eu.isygoit.mapper;

import eu.isygoit.dto.data.PaymentMinDto;
import eu.isygoit.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Payment}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface PaymentMinMapper extends EntityMapper<Payment, PaymentMinDto> {
}