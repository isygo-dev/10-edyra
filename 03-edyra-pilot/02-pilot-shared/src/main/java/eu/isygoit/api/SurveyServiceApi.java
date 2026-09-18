package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.dto.data.SurveyMinDto;

public interface SurveyServiceApi extends IMappedCrudApi<Long, SurveyMinDto, SurveyDto> {
}