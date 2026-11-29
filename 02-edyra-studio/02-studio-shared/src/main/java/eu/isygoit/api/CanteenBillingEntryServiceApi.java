package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.CanteenBillingEntryDto;
import eu.isygoit.dto.data.CanteenBillingEntryMinDto;

public interface CanteenBillingEntryServiceApi
        extends IMappedCrudApi<Long, CanteenBillingEntryMinDto, CanteenBillingEntryDto> {
}
