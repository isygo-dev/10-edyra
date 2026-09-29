package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.dto.data.KpiMinDto;

public interface KpiServiceApi extends IMappedCrudApi<Long, KpiMinDto, KpiDto> {
}