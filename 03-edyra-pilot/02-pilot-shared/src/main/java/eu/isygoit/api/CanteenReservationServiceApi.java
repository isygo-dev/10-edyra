package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;

public interface CanteenReservationServiceApi
        extends IMappedCrudApi<Long, CanteenReservationMinDto, CanteenReservationDto> {
}
