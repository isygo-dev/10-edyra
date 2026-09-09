package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolYearLinkedFileDto;
import eu.isygoit.model.SchoolYearLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface SchoolYear linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolYearLinkedFileMapper extends EntityMapper<SchoolYearLinkedFile, SchoolYearLinkedFileDto> {
}
