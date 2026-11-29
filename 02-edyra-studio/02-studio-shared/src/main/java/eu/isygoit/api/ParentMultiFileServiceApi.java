package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedMultiFileApi;
import eu.isygoit.dto.data.ParentLinkedFileDto;

/**
 * Multi-file API for {@link eu.isygoit.model.Parent}.
 * <p>
 * Mirrors {@link InstitutionMultiFileServiceApi} for consistency across the studio domain.
 */
public interface ParentMultiFileServiceApi extends IMappedMultiFileApi<ParentLinkedFileDto, Long> {
}