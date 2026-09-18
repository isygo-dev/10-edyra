package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.model.BudgetAllocation;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link BudgetAllocation} ↔ {@link BudgetAllocationDto}.
 * <p>
 * The {@code budget} write-side field is a business code (String) on both
 * sides — mapped one-to-one. The read-only {@code budgetRef} is not part of
 * the DTO and is therefore ignored on the DTO → entity direction.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetAllocationMapper extends EntityMapper<BudgetAllocation, BudgetAllocationDto> {
}