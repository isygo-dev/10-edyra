package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.StudentMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLinkedFileDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.StudentLinkedFileMapper;
import eu.isygoit.mapper.StudentMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Student;
import eu.isygoit.service.impl.StudentMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Multi-file controller for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionMultiFileController} for consistency across the pilot domain.
 */
@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = StudentMapper.class, minMapper = StudentMinMapper.class)
@InjectService(StudentMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/student")
public class StudentMultiFileController
        extends MappedMultiFileTenatController<Long, Student, StudentLinkedFileDto,
        StudentMinDto, StudentDto, StudentMultiFileService>
        implements StudentMultiFileServiceApi {

    @Autowired
    private StudentLinkedFileMapper studentLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return studentLinkedFileMapper;
    }
}