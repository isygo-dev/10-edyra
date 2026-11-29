package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SurveyQuestionDto;
import eu.isygoit.dto.data.SurveyQuestionMinDto;

public interface QuestionServiceApi
        extends IMappedCrudApi<Long, SurveyQuestionMinDto, SurveyQuestionDto> {
}