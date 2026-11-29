package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StudentTransportAssignmentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.StudentTransportAssignmentDto;
import eu.isygoit.dto.data.StudentTransportAssignmentMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.StudentTransportAssignmentMapper;
import eu.isygoit.mapper.StudentTransportAssignmentMinMapper;
import eu.isygoit.model.StudentTransportAssignment;
import eu.isygoit.service.impl.StudentTransportAssignmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Student transport assignment", description = "Endpoints for managing student transport assignments")
@RestController
@RequestMapping(path = "/api/v1/private/student-transport-assignment")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = StudentTransportAssignmentMapper.class,
        minMapper = StudentTransportAssignmentMinMapper.class,
        service = StudentTransportAssignmentService.class)
public class StudentTransportAssignmentController
        extends MappedCrudTenantController<Long, StudentTransportAssignment, StudentTransportAssignmentMinDto,
        StudentTransportAssignmentDto, StudentTransportAssignmentService>
        implements StudentTransportAssignmentServiceApi {
}
