package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.SubjectDto;
import eu.isygoit.dto.data.SubjectMinDto;

public interface SubjectServiceApi extends IMappedCrudApi<Long, SubjectMinDto, SubjectDto> {
}