package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.dto.data.TeacherMinDto;

public interface TeacherServiceApi extends IMappedCrudApi<Long, TeacherMinDto, TeacherDto> {
}