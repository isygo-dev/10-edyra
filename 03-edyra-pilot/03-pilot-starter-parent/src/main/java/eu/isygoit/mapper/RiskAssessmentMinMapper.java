package eu.isygoit.mapper;

import eu.isygoit.dto.data.RiskAssessmentMinDto;
import eu.isygoit.model.RiskAssessment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link RiskAssessment} — used in list /
 * lookup endpoints. See {@link RiskAssessmentMapper} for the detail
 * projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RiskAssessmentMinMapper extends EntityMapper<RiskAssessment, RiskAssessmentMinDto> {
}
