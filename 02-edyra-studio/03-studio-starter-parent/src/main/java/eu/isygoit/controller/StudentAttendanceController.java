package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StudentAttendanceServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.StudentAttendanceDto;
import eu.isygoit.dto.data.StudentAttendanceMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.StudentAttendanceMapper;
import eu.isygoit.mapper.StudentAttendanceMinMapper;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.service.impl.StudentAttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Student attendance", description = "Endpoints for managing student attendance")
@RestController
@RequestMapping(path = "/api/v1/private/student-attendance")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = StudentAttendanceMapper.class,
        minMapper = StudentAttendanceMinMapper.class,
        service = StudentAttendanceService.class)
public class StudentAttendanceController
        extends MappedCrudTenantController<Long, StudentAttendance, StudentAttendanceMinDto,
        StudentAttendanceDto, StudentAttendanceService>
        implements StudentAttendanceServiceApi {
}
