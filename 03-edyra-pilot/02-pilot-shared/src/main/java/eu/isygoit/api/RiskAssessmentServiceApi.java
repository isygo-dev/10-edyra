package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.dto.data.RiskAssessmentMinDto;

public interface RiskAssessmentServiceApi extends IMappedCrudApi<Long, RiskAssessmentMinDto, RiskAssessmentDto> {
}