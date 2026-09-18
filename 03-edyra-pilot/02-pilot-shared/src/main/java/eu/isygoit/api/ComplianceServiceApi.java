package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ComplianceDto;
import eu.isygoit.dto.data.ComplianceMinDto;

public interface ComplianceServiceApi extends IMappedCrudApi<Long, ComplianceMinDto, ComplianceDto> {
}