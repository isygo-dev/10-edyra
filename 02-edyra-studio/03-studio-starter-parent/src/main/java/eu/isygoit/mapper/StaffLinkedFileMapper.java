package eu.isygoit.mapper;

import eu.isygoit.dto.data.StaffLinkedFileDto;
import eu.isygoit.model.StaffLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link StaffLinkedFile} ↔ {@link StaffLinkedFileDto}.
 * <p>
 * Mirrors {@link InstitutionLinkedFileMapper} for consistency across the studio domain.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StaffLinkedFileMapper extends EntityMapper<StaffLinkedFile, StaffLinkedFileDto> {
}