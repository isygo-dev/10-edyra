package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ReceiptDto;

public interface ReceiptServiceApi
        extends IMappedCrudApi<Long, ReceiptDto, ReceiptDto> {
}