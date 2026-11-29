package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.dto.data.StudentAttendanceMinDto;

public interface StudentAttendanceServiceApi
        extends IMappedCrudApi<Long, StudentAttendanceMinDto, StudentAttendanceDto> {
}
