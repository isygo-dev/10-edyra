package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.dto.data.StudentHealthEventMinDto;

public interface StudentHealthEventServiceApi
        extends IMappedCrudApi<Long, StudentHealthEventMinDto, StudentHealthEventDto> {
}
