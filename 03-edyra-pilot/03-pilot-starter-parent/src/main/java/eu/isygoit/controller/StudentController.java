package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.com.rest.controller.ResponseFactory;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentLocationDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.StudentMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Student;
import eu.isygoit.service.impl.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    /**
     * Addresses of all the tenant's students (the dashboard's geographic data), tenant taken from the
     * authenticated caller.
     */
    @Override
    public ResponseEntity<List<StudentLocationDto>> getStudentLocations() {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            return ResponseFactory.responseOk(crudService().findLocations(tenant));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }
}
