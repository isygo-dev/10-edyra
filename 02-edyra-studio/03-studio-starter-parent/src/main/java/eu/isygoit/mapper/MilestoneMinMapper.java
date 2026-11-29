package eu.isygoit.mapper;

import eu.isygoit.dto.data.MilestoneMinDto;
import eu.isygoit.model.Milestone;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Milestone} — used in list /
 * lookup endpoints. See {@link MilestoneMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface MilestoneMinMapper extends EntityMapper<Milestone, MilestoneMinDto> {
}
