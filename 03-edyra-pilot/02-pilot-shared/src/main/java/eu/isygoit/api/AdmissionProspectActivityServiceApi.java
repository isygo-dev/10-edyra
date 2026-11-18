package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AdmissionProspectActivityDto;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "AdmissionProspectActivity", description = "Endpoints for managing the activities logged on a prospect")
public interface AdmissionProspectActivityServiceApi
        extends IMappedCrudApi<Long, AdmissionProspectActivityDto, AdmissionProspectActivityDto> {
}
