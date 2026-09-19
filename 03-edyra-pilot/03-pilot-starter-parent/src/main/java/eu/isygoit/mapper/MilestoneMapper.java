package eu.isygoit.mapper;

import eu.isygoit.dto.data.MilestoneDto;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.model.Milestone;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Milestone} ↔ {@link MilestoneDto}.
 * <p>
 * The {@code project} write-side field is a business code (String) on both
 * sides — mapped one-to-one. The read-only {@code projectRef} is not part
 * of the DTO.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface MilestoneMapper extends EntityMapper<Milestone, MilestoneDto> {
}