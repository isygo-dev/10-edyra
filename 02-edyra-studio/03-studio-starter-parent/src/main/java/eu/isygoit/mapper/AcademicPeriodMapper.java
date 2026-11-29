package eu.isygoit.mapper;

import eu.isygoit.dto.data.AcademicPeriodDto;
import eu.isygoit.model.AcademicPeriod;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AcademicPeriodMapper extends EntityMapper<AcademicPeriod, AcademicPeriodDto> {

}
