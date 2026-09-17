package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedImageApi;
import eu.isygoit.dto.data.StaffDto;

/**
 * Image API for {@link eu.isygoit.model.Staff}.
 * <p>
 * Mirrors {@link InstitutionImageServiceApi} for consistency across the pilot domain.
 */
public interface StaffImageServiceApi extends IMappedImageApi<Long, StaffDto> {
}