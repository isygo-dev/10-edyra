package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.ParentMapper;
import eu.isygoit.mapper.ParentMinMapper;
import eu.isygoit.model.Parent;
import eu.isygoit.service.impl.ParentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD controller for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionController} for consistency across the pilot domain.
 */
@Slf4j
@Validated
@Tag(name = "Parent", description = "Endpoints for managing parents")
@RestController
@RequestMapping(path = "/api/v1/private/parent")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = ParentMapper.class,
        minMapper = ParentMinMapper.class,
        service = ParentService.class)
public class ParentController
        extends MappedCrudTenantController<Long, Parent, ParentMinDto, ParentDto, ParentService>
        implements ParentServiceApi {
}