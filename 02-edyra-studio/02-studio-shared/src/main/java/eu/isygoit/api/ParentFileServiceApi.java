package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedFileApi;
import eu.isygoit.dto.data.ParentDto;

/**
 * Single-file API for {@link eu.isygoit.model.Parent}.
 * <p>
 * Mirrors {@link InstitutionFileServiceApi} for consistency across the studio domain.
 */
public interface ParentFileServiceApi extends IMappedFileApi<Long, ParentDto> {
}