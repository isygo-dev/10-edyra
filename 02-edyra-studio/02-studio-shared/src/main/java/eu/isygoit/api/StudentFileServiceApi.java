package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedFileApi;
import eu.isygoit.dto.data.StudentDto;

/**
 * Single-file API for {@link eu.isygoit.model.Student}.
 * <p>
 * Mirrors {@link InstitutionFileServiceApi} for consistency across the studio domain.
 */
public interface StudentFileServiceApi extends IMappedFileApi<Long, StudentDto> {
}