package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;

/**
 * CRUD API for {@link eu.isygoit.model.Staff}.
 * <p>
 * Mirrors {@link InstitutionServiceApi} for consistency across the studio domain.
 */
public interface StaffServiceApi extends IMappedCrudApi<Long, StaffMinDto, StaffDto> {
}
