package eu.isygoit.mapper;

import eu.isygoit.dto.data.ServiceLinkedFileDto;
import eu.isygoit.model.ServiceLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mirrors {@link StudentLinkedFileMapper} for consistency across the studio domain.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ServiceLinkedFileMapper extends EntityMapper<ServiceLinkedFile, ServiceLinkedFileDto> {
}