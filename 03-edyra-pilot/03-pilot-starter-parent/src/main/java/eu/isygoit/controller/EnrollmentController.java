package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.EnrollmentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.EnrollmentMapper;
import eu.isygoit.mapper.EnrollmentMinMapper;
import eu.isygoit.model.Enrollment;
import eu.isygoit.service.impl.EnrollmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Enrollment", description = "Endpoints for managing enrollments")
@RestController
@RequestMapping(path = "/api/v1/private/enrollment")
//@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN')")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = EnrollmentMapper.class,
        minMapper = EnrollmentMinMapper.class,
        service = EnrollmentService.class)
public class EnrollmentController
        extends MappedCrudTenantController<Long, Enrollment, EnrollmentMinDto, EnrollmentDto, EnrollmentService>
        implements EnrollmentServiceApi {
}