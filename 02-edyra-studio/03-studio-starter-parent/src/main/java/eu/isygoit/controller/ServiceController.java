package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ServiceServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ServiceDto;
import eu.isygoit.dto.data.ServiceMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.ServiceMapper;
import eu.isygoit.mapper.ServiceMinMapper;
import eu.isygoit.service.impl.ServiceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD controller for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentController} for consistency across the studio domain.
 * <p>Uses the fully-qualified entity name to avoid a clash with
 * {@link org.springframework.stereotype.Service}.
 */
@Slf4j
@Validated
@Tag(name = "Service", description = "Endpoints for managing services")
@RestController
@RequestMapping(path = "/api/v1/private/service")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = ServiceMapper.class,
        minMapper = ServiceMinMapper.class,
        service = ServiceService.class)
public class ServiceController
        extends MappedCrudTenantController<Long, eu.isygoit.model.Service,
        ServiceMinDto, ServiceDto, ServiceService>
        implements ServiceServiceApi {
}