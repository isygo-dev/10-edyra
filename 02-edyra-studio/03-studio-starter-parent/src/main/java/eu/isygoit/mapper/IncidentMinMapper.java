package eu.isygoit.mapper;

import eu.isygoit.dto.data.IncidentMinDto;
import eu.isygoit.model.Incident;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Incident}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface IncidentMinMapper extends EntityMapper<Incident, IncidentMinDto> {
}