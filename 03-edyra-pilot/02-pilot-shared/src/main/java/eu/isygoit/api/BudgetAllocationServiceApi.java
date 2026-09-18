package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationMinDto;

public interface BudgetAllocationServiceApi extends IMappedCrudApi<Long, BudgetAllocationMinDto, BudgetAllocationDto> {
}