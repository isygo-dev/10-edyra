package eu.isygoit.mapper;

import eu.isygoit.dto.data.SurveyDto;
import eu.isygoit.model.Survey;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Survey} ↔ {@link SurveyDto}.
 * <p>
 * The {@code questions} collection is mapped via
 * {@link SurveyQuestionMapper}, targeting the nested
 * {@code QuestionDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SurveyMapper extends EntityMapper<Survey, SurveyDto> {
}