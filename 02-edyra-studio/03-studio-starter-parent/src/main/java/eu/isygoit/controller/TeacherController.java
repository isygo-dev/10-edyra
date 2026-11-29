package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TeacherServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TeacherDto;
import eu.isygoit.dto.data.TeacherMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.TeacherMapper;
import eu.isygoit.mapper.TeacherMinMapper;
import eu.isygoit.model.Teacher;
import eu.isygoit.service.impl.TeacherService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Teacher", description = "Endpoints for managing teachers")
@RestController
@RequestMapping(path = "/api/v1/private/teacher")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = TeacherMapper.class,
        minMapper = TeacherMinMapper.class,
        service = TeacherService.class)
public class TeacherController
        extends MappedCrudTenantController<Long, Teacher, TeacherMinDto, TeacherDto, TeacherService>
        implements TeacherServiceApi {
}