package eu.isygoit.mapper;

import eu.isygoit.dto.data.SurveyQuestionAnswerMinDto;
import eu.isygoit.model.SurveyQuestionAnswer;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link SurveyQuestionAnswer} — used in list / lookup
 * endpoints. See {@link SurveyQuestionAnswerMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SurveyQuestionAnswerMinMapper extends EntityMapper<SurveyQuestionAnswer, SurveyQuestionAnswerMinDto> {
}
