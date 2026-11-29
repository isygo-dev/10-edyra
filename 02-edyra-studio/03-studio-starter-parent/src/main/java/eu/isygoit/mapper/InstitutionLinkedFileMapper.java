package eu.isygoit.mapper;

import eu.isygoit.dto.data.InstitutionLinkedFileDto;
import eu.isygoit.model.InstitutionLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface SchoolLevel linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface InstitutionLinkedFileMapper extends EntityMapper<InstitutionLinkedFile, InstitutionLinkedFileDto> {
}
