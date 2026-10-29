package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.IncidentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.IncidentDto;
import eu.isygoit.dto.data.IncidentMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.IncidentMapper;
import eu.isygoit.mapper.IncidentMinMapper;
import eu.isygoit.model.Incident;
import eu.isygoit.service.impl.IncidentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Incident", description = "Endpoints for managing incidents")
@RestController
@RequestMapping(path = "/api/v1/private/incident")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = IncidentMapper.class,
        minMapper = IncidentMinMapper.class,
        service = IncidentService.class)
public class IncidentController
        extends MappedCrudTenantController<Long, Incident, IncidentMinDto, IncidentDto, IncidentService>
        implements IncidentServiceApi {
}