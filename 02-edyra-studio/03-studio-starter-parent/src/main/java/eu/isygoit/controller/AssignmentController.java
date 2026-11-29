package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AssignmentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.dto.data.AssignmentMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.AssignmentMapper;
import eu.isygoit.mapper.AssignmentMinMapper;
import eu.isygoit.model.Assignment;
import eu.isygoit.service.impl.AssignmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Assignment", description = "Endpoints for managing assignments")
@RestController
@RequestMapping(path = "/api/v1/private/assignment")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = AssignmentMapper.class,
        minMapper = AssignmentMinMapper.class,
        service = AssignmentService.class)
public class AssignmentController
        extends MappedCrudTenantController<Long, Assignment, AssignmentMinDto, AssignmentDto, AssignmentService>
        implements AssignmentServiceApi {
}