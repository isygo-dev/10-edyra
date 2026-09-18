package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.model.BudgetLineItem;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link BudgetLineItem} ↔ {@link BudgetLineItemDto}.
 * <p>
 * Keeps the historical {@code BudgetLineMapper} name. The {@code budget}
 * write-side field is a business code (String) on both sides.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetLineMapper extends EntityMapper<BudgetLineItem, BudgetLineItemDto> {
}