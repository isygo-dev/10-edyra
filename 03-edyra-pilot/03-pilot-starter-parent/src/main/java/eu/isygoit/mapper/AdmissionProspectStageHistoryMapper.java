package eu.isygoit.mapper;

import eu.isygoit.dto.data.AdmissionProspectStageHistoryDto;
import eu.isygoit.model.AdmissionProspectStageHistory;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AdmissionProspectStageHistoryMapper extends EntityMapper<AdmissionProspectStageHistory, AdmissionProspectStageHistoryDto> {
}