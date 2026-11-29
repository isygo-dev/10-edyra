package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetMinDto;

public interface BudgetServiceApi extends IMappedCrudApi<Long, BudgetMinDto, BudgetDto> {

}
