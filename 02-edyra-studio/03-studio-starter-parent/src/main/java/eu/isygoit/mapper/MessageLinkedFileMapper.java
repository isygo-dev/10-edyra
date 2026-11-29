package eu.isygoit.mapper;

import eu.isygoit.dto.data.MessageLinkedFileDto;
import eu.isygoit.model.MessageLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link MessageLinkedFile} ↔ {@link MessageLinkedFileDto}.
 * <p>
 * Mirrors {@link InstitutionLinkedFileMapper} and {@link StaffLinkedFileMapper}
 * for consistency across the studio domain.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface MessageLinkedFileMapper extends EntityMapper<MessageLinkedFile, MessageLinkedFileDto> {
}