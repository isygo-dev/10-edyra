package eu.isygoit.mapper;

import eu.isygoit.dto.data.AssignmentMinDto;
import eu.isygoit.model.Assignment;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Assignment} — used in list /
 * lookup endpoints. See {@link AssignmentMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AssignmentMinMapper extends EntityMapper<Assignment, AssignmentMinDto> {
}
