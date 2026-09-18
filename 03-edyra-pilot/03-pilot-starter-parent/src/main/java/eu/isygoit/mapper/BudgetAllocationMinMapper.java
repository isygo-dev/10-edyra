package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetAllocationMinDto;
import eu.isygoit.model.BudgetAllocation;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link BudgetAllocation}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetAllocationMinMapper extends EntityMapper<BudgetAllocation, BudgetAllocationMinDto> {
}