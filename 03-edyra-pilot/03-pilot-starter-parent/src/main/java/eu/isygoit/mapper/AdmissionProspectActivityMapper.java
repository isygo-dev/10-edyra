package eu.isygoit.mapper;

import eu.isygoit.dto.data.AdmissionProspectActivityDto;
import eu.isygoit.model.AdmissionProspectActivity;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AdmissionProspectActivityMapper extends EntityMapper<AdmissionProspectActivity, AdmissionProspectActivityDto> {
}