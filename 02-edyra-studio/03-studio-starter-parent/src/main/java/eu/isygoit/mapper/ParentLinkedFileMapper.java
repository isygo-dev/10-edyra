package eu.isygoit.mapper;

import eu.isygoit.dto.data.ParentLinkedFileDto;
import eu.isygoit.model.ParentLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link ParentLinkedFile} ↔ {@link ParentLinkedFileDto}.
 * <p>
 * Mirrors {@link InstitutionLinkedFileMapper} / {@link StaffLinkedFileMapper} /
 * {@link StudentLinkedFileMapper} for consistency across the studio domain.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ParentLinkedFileMapper extends EntityMapper<ParentLinkedFile, ParentLinkedFileDto> {
}