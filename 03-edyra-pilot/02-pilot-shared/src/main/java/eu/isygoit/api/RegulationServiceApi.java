package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.dto.data.RegulationMinDto;

public interface RegulationServiceApi extends IMappedCrudApi<Long, RegulationMinDto, RegulationDto> {

}
