package eu.isygoit.mapper;

import eu.isygoit.dto.data.RiskAssessmentDto;
import eu.isygoit.model.RiskAssessment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link RiskAssessment} ↔ {@link RiskAssessmentDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RiskAssessmentMapper extends EntityMapper<RiskAssessment, RiskAssessmentDto> {
}