package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;

/**
 * CRUD API for {@link eu.isygoit.model.Parent}.
 * <p>
 * Mirrors {@link InstitutionServiceApi} for consistency across the pilot domain.
 */
public interface ParentServiceApi extends IMappedCrudApi<Long, ParentMinDto, ParentDto> {
}