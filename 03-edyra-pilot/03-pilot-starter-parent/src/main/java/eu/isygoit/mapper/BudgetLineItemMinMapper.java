package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetLineItemMinDto;
import eu.isygoit.model.BudgetLineItem;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link BudgetLineItem}. Complements
 * {@link BudgetLineMapper} (detail projection).
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetLineItemMinMapper extends EntityMapper<BudgetLineItem, BudgetLineItemMinDto> {
}