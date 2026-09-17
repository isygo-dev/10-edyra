package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.StudentFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedFileTenantController;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.mapper.StudentMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Student;
import eu.isygoit.service.impl.StudentFileService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Single-file controller for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionFileController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = StudentMapper.class, minMapper = StudentMinMapper.class)
@InjectService(StudentFileService.class)
@RestController
@RequestMapping("/api/v1/private/student")
public class StudentFileController
        extends MappedFileTenantController<Long, Student, StudentMinDto, StudentDto, StudentFileService>
        implements StudentFileServiceApi {
}