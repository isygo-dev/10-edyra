package eu.isygoit.mapper;

import eu.isygoit.dto.data.AdmissionProspectConsentEventDto;
import eu.isygoit.model.AdmissionProspectConsentEvent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AdmissionProspectConsentEventMapper extends EntityMapper<AdmissionProspectConsentEvent, AdmissionProspectConsentEventDto> {
}