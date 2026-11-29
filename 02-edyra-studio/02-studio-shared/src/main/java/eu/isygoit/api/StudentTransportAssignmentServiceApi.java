package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.dto.data.StudentTransportAssignmentMinDto;

public interface StudentTransportAssignmentServiceApi
        extends IMappedCrudApi<Long, StudentTransportAssignmentMinDto, StudentTransportAssignmentDto> {
}
