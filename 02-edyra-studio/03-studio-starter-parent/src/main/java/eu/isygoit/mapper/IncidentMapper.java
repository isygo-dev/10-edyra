package eu.isygoit.mapper;

import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.model.Incident;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Incident} ↔ {@link IncidentDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface IncidentMapper extends EntityMapper<Incident, IncidentDto> {
}