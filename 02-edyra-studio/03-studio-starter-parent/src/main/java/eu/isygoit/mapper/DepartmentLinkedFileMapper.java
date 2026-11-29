package eu.isygoit.mapper;

import eu.isygoit.dto.data.DepartmentLinkedFileDto;
import eu.isygoit.model.DepartmentLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mirrors {@link StudentLinkedFileMapper} for consistency across the studio domain.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface DepartmentLinkedFileMapper extends EntityMapper<DepartmentLinkedFile, DepartmentLinkedFileDto> {
}