package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedImageApi;
import eu.isygoit.dto.data.DepartmentDto;

/**
 * Image API for {@link eu.isygoit.model.Department}.
 * <p>Mirrors {@link StudentImageServiceApi} for consistency across the studio domain.
 */
public interface DepartmentImageServiceApi extends IMappedImageApi<Long, DepartmentDto> {
}