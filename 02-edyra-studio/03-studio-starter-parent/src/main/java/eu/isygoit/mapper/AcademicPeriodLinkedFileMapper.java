package eu.isygoit.mapper;

import eu.isygoit.dto.data.AcademicPeriodLinkedFileDto;
import eu.isygoit.model.AcademicPeriodLinkedFile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * The interface AcademicPeriod linked file mapper.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AcademicPeriodLinkedFileMapper extends EntityMapper<AcademicPeriodLinkedFile, AcademicPeriodLinkedFileDto> {
}
