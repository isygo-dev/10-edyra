package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.InstitutionDto;
import eu.isygoit.dto.data.InstitutionMinDto;

public interface InstitutionServiceApi extends IMappedCrudApi<Long, InstitutionMinDto, InstitutionDto> {

}
