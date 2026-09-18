package eu.isygoit.mapper;

import eu.isygoit.dto.data.QuestionDto;
import eu.isygoit.model.Question;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Question} ↔ {@code QuestionDto}.
 * <p>
 * The {@code survey} write-side field is a business code (String) on both
 * sides — mapped one-to-one. The read-only {@code surveyRef} is not part of
 * the nested DTO.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface QuestionMapper extends EntityMapper<Question, QuestionDto> {
}