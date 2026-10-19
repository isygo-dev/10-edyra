package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentMinDto;

public interface DepartmentServiceApi extends IMappedCrudApi<Long, DepartmentMinDto, DepartmentDto> {
}