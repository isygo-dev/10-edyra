package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SurveyQuestionAnswerMinDto;
import eu.isygoit.dto.data.SurveyQuestionSurveyQuestionAnswerDto;

public interface AnswerServiceApi extends IMappedCrudApi<Long, SurveyQuestionAnswerMinDto, SurveyQuestionSurveyQuestionAnswerDto> {
}