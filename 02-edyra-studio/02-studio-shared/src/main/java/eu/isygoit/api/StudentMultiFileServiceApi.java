package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedMultiFileApi;
import eu.isygoit.dto.data.StudentLinkedFileDto;

/**
 * Multi-file API for {@link eu.isygoit.model.Student}.
 * <p>
 * Mirrors {@link InstitutionMultiFileServiceApi} for consistency across the studio domain.
 */
public interface StudentMultiFileServiceApi extends IMappedMultiFileApi<StudentLinkedFileDto, Long> {
}