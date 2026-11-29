package eu.isygoit.mapper;

import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.model.Compliance;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Compliance} ↔ {@link ComplianceDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ComplianceMapper extends EntityMapper<Compliance, ComplianceDto> {
}