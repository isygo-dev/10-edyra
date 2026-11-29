package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedFileApi;
import eu.isygoit.dto.data.DepartmentDto;

/**
 * Single-file API for {@link eu.isygoit.model.Department}.
 * <p>Mirrors {@link StudentFileServiceApi} for consistency across the studio domain.
 */
public interface DepartmentFileServiceApi extends IMappedFileApi<Long, DepartmentDto> {
}