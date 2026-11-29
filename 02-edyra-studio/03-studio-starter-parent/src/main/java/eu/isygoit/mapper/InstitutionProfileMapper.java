package eu.isygoit.mapper;

import eu.isygoit.dto.data.InstitutionProfileDto;
import eu.isygoit.model.InstitutionProfile;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface InstitutionProfileMapper extends EntityMapper<InstitutionProfile, InstitutionProfileDto> {

}
