package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.model.BudgetLineItem;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetLineMapper extends EntityMapper<BudgetLineItem, BudgetLineItemDto> {

}
