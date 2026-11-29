package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineItemMinDto;

public interface BudgetLineServiceApi extends IMappedCrudApi<Long, BudgetLineItemMinDto, BudgetLineItemDto> {
}