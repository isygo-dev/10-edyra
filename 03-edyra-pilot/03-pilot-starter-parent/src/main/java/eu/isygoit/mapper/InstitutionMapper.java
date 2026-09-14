package eu.isygoit.mapper;

import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.SchoolYearDto;
import eu.isygoit.model.Institution;
import eu.isygoit.model.SchoolYear;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface InstitutionMapper extends EntityMapper<Institution, InstitutionDto> {

}
