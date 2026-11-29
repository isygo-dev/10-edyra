package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ResourceServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ResourceDto;
import eu.isygoit.dto.data.ResourceMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.ResourceMapper;
import eu.isygoit.mapper.ResourceMinMapper;
import eu.isygoit.model.Resource;
import eu.isygoit.service.impl.ResourceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The type School Level controller.
 */
@Slf4j
@Validated
@Tag(name = "Resource", description = "Endpoints for managing resource")
@RestController
@RequestMapping(path = "/api/v1/private/resource")
@InjectMapperAndService(handler = StudioExceptionHandler.class, mapper = ResourceMapper.class, minMapper = ResourceMinMapper.class, service = ResourceService.class)
public class ResourceController extends MappedCrudTenantController<Long, Resource, ResourceMinDto, ResourceDto, ResourceService>
        implements ResourceServiceApi {

}
