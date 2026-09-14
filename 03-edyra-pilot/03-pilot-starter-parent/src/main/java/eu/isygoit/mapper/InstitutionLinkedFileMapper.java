package eu.isygoit.mapper;

import eu.isygoit.dto.data.InstitutionLinkedFileDto;
import eu.isygoit.dto.data.SchoolLevelLinkedFileDto;
import eu.isygoit.model.InstitutionLinkedFile;
import eu.isygoit.model.SchoolLevelLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface SchoolLevel linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface InstitutionLinkedFileMapper extends EntityMapper<InstitutionLinkedFile, InstitutionLinkedFileDto> {
}
