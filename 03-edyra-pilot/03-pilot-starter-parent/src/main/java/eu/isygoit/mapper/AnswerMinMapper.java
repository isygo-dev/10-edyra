package eu.isygoit.mapper;

import eu.isygoit.dto.data.AnswerMinDto;
import eu.isygoit.model.Answer;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Answer} — used in list / lookup
 * endpoints. See {@link AnswerMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AnswerMinMapper extends EntityMapper<Answer, AnswerMinDto> {
}
