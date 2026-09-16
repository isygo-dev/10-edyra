package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.model.BudgetLineLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface BudgetLineItem linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetLineLinkedFileMapper extends EntityMapper<BudgetLineLinkedFile, BudgetLineLinkedFileDto> {
}
