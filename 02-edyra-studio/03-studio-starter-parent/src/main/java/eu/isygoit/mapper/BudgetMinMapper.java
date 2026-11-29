package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.model.Budget;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Budget}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetMinMapper extends EntityMapper<Budget, BudgetMinDto> {
}