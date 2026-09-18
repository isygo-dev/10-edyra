package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.dto.data.IncidentMinDto;

public interface IncidentServiceApi extends IMappedCrudApi<Long, IncidentMinDto, IncidentDto> {
}