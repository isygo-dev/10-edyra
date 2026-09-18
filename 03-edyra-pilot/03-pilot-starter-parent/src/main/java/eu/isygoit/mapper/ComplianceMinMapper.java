package eu.isygoit.mapper;

import eu.isygoit.dto.data.ComplianceMinDto;
import eu.isygoit.model.Compliance;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Compliance}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ComplianceMinMapper extends EntityMapper<Compliance, ComplianceMinDto> {
}