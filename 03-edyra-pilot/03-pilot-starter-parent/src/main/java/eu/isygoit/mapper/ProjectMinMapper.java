package eu.isygoit.mapper;

import eu.isygoit.dto.data.ProjectMinDto;
import eu.isygoit.model.Project;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link Project}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ProjectMinMapper extends EntityMapper<Project, ProjectMinDto> {
}