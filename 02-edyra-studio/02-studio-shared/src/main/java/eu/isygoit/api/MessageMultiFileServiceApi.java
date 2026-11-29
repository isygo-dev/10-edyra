package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedMultiFileApi;
import eu.isygoit.dto.data.MessageLinkedFileDto;

/**
 * Multi-file API for {@link eu.isygoit.model.Message}.
 * <p>
 * Mirrors {@link InstitutionMultiFileServiceApi} for consistency across the studio domain.
 */
public interface MessageMultiFileServiceApi extends IMappedMultiFileApi<MessageLinkedFileDto, Long> {
}