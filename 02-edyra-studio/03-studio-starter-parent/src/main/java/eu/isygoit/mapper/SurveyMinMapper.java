package eu.isygoit.mapper;

import eu.isygoit.dto.data.SurveyMinDto;
import eu.isygoit.model.Survey;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Survey}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SurveyMinMapper extends EntityMapper<Survey, SurveyMinDto> {
}