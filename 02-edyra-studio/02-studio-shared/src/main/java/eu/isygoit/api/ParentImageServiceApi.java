package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedImageApi;
import eu.isygoit.dto.data.ParentDto;

/**
 * Image API for {@link eu.isygoit.model.Parent}.
 * <p>
 * Mirrors {@link InstitutionImageServiceApi} for consistency across the studio domain.
 */
public interface ParentImageServiceApi extends IMappedImageApi<Long, ParentDto> {
}