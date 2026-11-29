package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.AssignmentMinDto;

public interface AssignmentServiceApi extends IMappedCrudApi<Long, AssignmentMinDto, AssignmentDto> {
}