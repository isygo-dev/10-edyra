package eu.isygoit.mapper;

import eu.isygoit.dto.data.SurveyQuestionSurveyQuestionAnswerDto;
import eu.isygoit.model.SurveyQuestionAnswer;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link SurveyQuestionAnswer} ↔ {@code SurveyDto.AnswerDto}.
 * <p>
 * The {@code question} write-side field is a {@code Long} on both sides
 * (parent {@code Question} is not codifiable) — mapped one-to-one.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SurveyQuestionAnswerMapper extends EntityMapper<SurveyQuestionAnswer, SurveyQuestionSurveyQuestionAnswerDto> {
}