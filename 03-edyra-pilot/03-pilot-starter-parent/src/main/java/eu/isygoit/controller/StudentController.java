package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.StudentMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Student;
import eu.isygoit.service.impl.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD controller for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionController} for consistency across the pilot domain.
 */
@Slf4j
@Validated
@Tag(name = "Student", description = "Endpoints for managing students")
@RestController
@RequestMapping(path = "/api/v1/private/student")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = StudentMapper.class,
        minMapper = StudentMinMapper.class,
        service = StudentService.class)
public class StudentController
        extends MappedCrudTenantController<Long, Student, StudentMinDto, StudentDto, StudentService>
        implements StudentServiceApi {
}