package eu.isygoit.mapper;

import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Payment} ↔ {@link PaymentDto}.
 * <p>
 * The {@code enrollment} write-side field is a {@code Long} on both sides
 * (parent {@code Enrollment} is not codifiable) — mapped one-to-one.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface PaymentMapper extends EntityMapper<Payment, PaymentDto> {
}