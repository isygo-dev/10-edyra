package eu.isygoit.mapper;

import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.model.BudgetAllocationLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface BudgetAllocation linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface BudgetAllocationLinkedFileMapper extends EntityMapper<BudgetAllocationLinkedFile, BudgetAllocationLinkedFileDto> {
}
