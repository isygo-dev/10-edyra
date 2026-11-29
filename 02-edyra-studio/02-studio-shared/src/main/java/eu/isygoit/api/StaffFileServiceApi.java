package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedFileApi;
import eu.isygoit.dto.data.StaffDto;

/**
 * Single-file API for {@link eu.isygoit.model.Staff}.
 * <p>
 * Mirrors {@link InstitutionFileServiceApi} for consistency across the studio domain.
 */
public interface StaffFileServiceApi extends IMappedFileApi<Long, StaffDto> {
}