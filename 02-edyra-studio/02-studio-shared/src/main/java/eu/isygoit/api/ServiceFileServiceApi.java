package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedFileApi;
import eu.isygoit.dto.data.ServiceDto;

/**
 * Single-file API for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentFileServiceApi} for consistency across the studio domain.
 */
public interface ServiceFileServiceApi extends IMappedFileApi<Long, ServiceDto> {
}