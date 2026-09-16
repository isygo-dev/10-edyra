package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.model.Budget;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetMapper extends EntityMapper<Budget, BudgetDto> {

}
