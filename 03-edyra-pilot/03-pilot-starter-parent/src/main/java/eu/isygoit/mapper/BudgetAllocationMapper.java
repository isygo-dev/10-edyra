package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.model.BudgetAllocation;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetAllocationMapper extends EntityMapper<BudgetAllocation, BudgetAllocationDto> {

}
