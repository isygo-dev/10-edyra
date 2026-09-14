package eu.isygoit.mapper;

import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionMinDto;
import eu.isygoit.model.Institution;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface InstitutionMinMapper extends EntityMapper<Institution, InstitutionMinDto> {

}
