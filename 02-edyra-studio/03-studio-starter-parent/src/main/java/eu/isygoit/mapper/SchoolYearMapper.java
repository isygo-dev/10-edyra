package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.model.SchoolYear;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolYearMapper extends EntityMapper<SchoolYear, SchoolYearDto> {

}
