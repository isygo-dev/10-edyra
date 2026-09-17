package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;

/**
 * CRUD API for {@link eu.isygoit.model.Student}.
 * <p>
 * Mirrors {@link InstitutionServiceApi} for consistency across the pilot domain.
 */
public interface StudentServiceApi extends IMappedCrudApi<Long, StudentMinDto, StudentDto> {
}