package eu.isygoit.mapper;

import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.model.AdmissionProspect;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AdmissionProspectMinMapper extends EntityMapper<AdmissionProspect, AdmissionProspectMinDto> {
}