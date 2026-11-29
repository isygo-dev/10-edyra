package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.model.BudgetLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface Budget linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetLinkedFileMapper extends EntityMapper<BudgetLinkedFile, BudgetLinkedFileDto> {
}
