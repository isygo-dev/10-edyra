package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.dto.data.PaymentMinDto;

public interface PaymentServiceApi extends IMappedCrudApi<Long, PaymentMinDto, PaymentDto> {
}