package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.model.StudentLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link StudentLinkedFile} ↔ {@link StudentLinkedFileDto}.
 * <p>
 * Mirrors {@link InstitutionLinkedFileMapper} and {@link StaffLinkedFileMapper}
 * for consistency across the studio domain.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentLinkedFileMapper extends EntityMapper<StudentLinkedFile, StudentLinkedFileDto> {
}