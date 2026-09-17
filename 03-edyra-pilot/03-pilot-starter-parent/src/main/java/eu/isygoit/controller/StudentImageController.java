package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.StudentImageServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedImageTenantController;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.mapper.StudentMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Student;
import eu.isygoit.service.impl.StudentImageService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Image controller for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionImageController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = StudentMapper.class, minMapper = StudentMinMapper.class)
@InjectService(StudentImageService.class)
@RestController
@RequestMapping("/api/v1/private/student")
public class StudentImageController
        extends MappedImageTenantController<Long, Student, StudentMinDto, StudentDto, StudentImageService>
        implements StudentImageServiceApi {
}