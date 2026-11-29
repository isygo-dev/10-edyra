package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ProjectDto;
import eu.isygoit.dto.data.ProjectMinDto;

public interface ProjectServiceApi extends IMappedCrudApi<Long, ProjectMinDto, ProjectDto> {
}