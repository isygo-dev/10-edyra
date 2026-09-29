package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ReceiptDto;
import eu.isygoit.dto.data.ReceiptMinDto;

public interface ReceiptServiceApi
        extends IMappedCrudApi<Long, ReceiptMinDto, ReceiptDto> {
}