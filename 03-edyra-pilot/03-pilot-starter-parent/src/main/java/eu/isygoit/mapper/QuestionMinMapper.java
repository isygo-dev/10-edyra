package eu.isygoit.mapper;

import eu.isygoit.dto.data.QuestionMinDto;
import eu.isygoit.model.Question;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Question} — used in list /
 * lookup endpoints. See {@link QuestionMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface QuestionMinMapper extends EntityMapper<Question, QuestionMinDto> {
}
