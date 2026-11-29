package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.DepartmentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.DepartmentDto;
import eu.isygoit.dto.data.DepartmentMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.DepartmentMapper;
import eu.isygoit.mapper.DepartmentMinMapper;
import eu.isygoit.model.Department;
import eu.isygoit.service.impl.DepartmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD controller for {@link Department}.
 * <p>Mirrors {@link StudentController} for consistency across the studio domain.
 */
@Slf4j
@Validated
@Tag(name = "Department", description = "Endpoints for managing departments and services")
@RestController
@RequestMapping(path = "/api/v1/private/department")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = DepartmentMapper.class,
        minMapper = DepartmentMinMapper.class,
        service = DepartmentService.class)
public class DepartmentController
        extends MappedCrudTenantController<Long, Department, DepartmentMinDto, DepartmentDto, DepartmentService>
        implements DepartmentServiceApi {
}