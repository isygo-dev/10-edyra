package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedMultiFileApi;
import eu.isygoit.dto.data.DepartmentLinkedFileDto;

/**
 * Multi-file API for {@link eu.isygoit.model.Department}.
 * <p>Mirrors {@link StudentMultiFileServiceApi} for consistency across the studio domain.
 */
public interface DepartmentMultiFileServiceApi
        extends IMappedMultiFileApi<DepartmentLinkedFileDto, Long> {
}