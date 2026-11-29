package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedMultiFileApi;
import eu.isygoit.dto.data.ServiceLinkedFileDto;

/**
 * Multi-file API for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentMultiFileServiceApi} for consistency across the studio domain.
 */
public interface ServiceMultiFileServiceApi
        extends IMappedMultiFileApi<ServiceLinkedFileDto, Long> {
}