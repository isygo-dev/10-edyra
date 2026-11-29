package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.model.TimeTableConfiguration;

public interface ITimeTableConfigurationService
        extends ICrudTenantServiceOperations<Long, TimeTableConfiguration> {

    TimeTableConfigurationDto findByScope(String tenant, String schoolYear, String site);

    TimeTableConfigurationDto saveAggregate(String tenant, TimeTableConfigurationDto configuration);
}
