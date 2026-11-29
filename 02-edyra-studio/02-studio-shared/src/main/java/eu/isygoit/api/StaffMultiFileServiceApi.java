package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedMultiFileApi;
import eu.isygoit.dto.data.StaffLinkedFileDto;

/**
 * Multi-file API for {@link eu.isygoit.model.Staff}.
 * <p>
 * Mirrors {@link InstitutionMultiFileServiceApi} for consistency across the studio domain.
 */
public interface StaffMultiFileServiceApi extends IMappedMultiFileApi<StaffLinkedFileDto, Long> {
}