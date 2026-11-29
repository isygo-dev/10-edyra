package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TimeTableConfigurationServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TimeTableConfigurationDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.TimeTableConfigurationMapper;
import eu.isygoit.model.TimeTableConfiguration;
import eu.isygoit.service.impl.TimeTableConfigurationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@Tag(name = "Time table configuration", description = "Manage timetable calendar configuration")
@RestController
@RequestMapping(path = "/api/v1/private/timetable-configuration")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = TimeTableConfigurationMapper.class,
        minMapper = TimeTableConfigurationMapper.class,
        service = TimeTableConfigurationService.class)
public class TimeTableConfigurationController
        extends MappedCrudTenantController<Long, TimeTableConfiguration,
        TimeTableConfigurationDto, TimeTableConfigurationDto, TimeTableConfigurationService>
        implements TimeTableConfigurationServiceApi {

    @Override
    public ResponseEntity<TimeTableConfigurationDto> findByScope(String schoolYear, String site) {
        try {
            return ResponseEntity.ok(crudService().findByScope(tenant(), schoolYear, site));
        } catch (eu.isygoit.exception.ObjectNotFoundException exception) {
            return ResponseEntity.noContent().build();
        }
    }

    @Override
    public ResponseEntity<TimeTableConfigurationDto> saveAggregate(TimeTableConfigurationDto configuration) {
        return ResponseEntity.ok(crudService().saveAggregate(tenant(), configuration));
    }

    private String tenant() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        return tenant;
    }
}
