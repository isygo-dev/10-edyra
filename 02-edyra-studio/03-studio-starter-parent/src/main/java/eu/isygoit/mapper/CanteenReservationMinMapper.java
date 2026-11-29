package eu.isygoit.mapper;

import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.model.CanteenReservation;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CanteenReservationMinMapper
        extends EntityMapper<CanteenReservation, CanteenReservationMinDto> {
}
