package eu.isygoit.mapper;

import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.model.AdmissionProspect;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AdmissionProspectMapper extends EntityMapper<AdmissionProspect, AdmissionProspectDto> {
}