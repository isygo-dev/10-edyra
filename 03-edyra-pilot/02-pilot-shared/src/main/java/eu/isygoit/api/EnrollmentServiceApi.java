package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.EnrollmentMinDto;

public interface EnrollmentServiceApi extends IMappedCrudApi<Long, EnrollmentMinDto, EnrollmentDto> {
}