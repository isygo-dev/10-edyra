package eu.isygoit.mapper;

import eu.isygoit.dto.data.AnswerDto;
import eu.isygoit.model.Answer;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Answer} ↔ {@code SurveyDto.AnswerDto}.
 * <p>
 * The {@code question} write-side field is a {@code Long} on both sides
 * (parent {@code Question} is not codifiable) — mapped one-to-one.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AnswerMapper extends EntityMapper<Answer, AnswerDto> {
}