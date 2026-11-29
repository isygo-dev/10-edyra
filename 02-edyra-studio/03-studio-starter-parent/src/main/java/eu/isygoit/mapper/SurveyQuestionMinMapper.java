package eu.isygoit.mapper;

import eu.isygoit.dto.data.SurveyQuestionMinDto;
import eu.isygoit.model.SurveyQuestion;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link SurveyQuestion} — used in list /
 * lookup endpoints. See {@link SurveyQuestionMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SurveyQuestionMinMapper extends EntityMapper<SurveyQuestion, SurveyQuestionMinDto> {
}
