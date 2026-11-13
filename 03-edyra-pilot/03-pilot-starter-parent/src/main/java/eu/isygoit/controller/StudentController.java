package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.dto.data.StatusChangeDto;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.service.StatusWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.com.rest.controller.ResponseFactory;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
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
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = StudentMapper.class,
        minMapper = StudentMinMapper.class,
        service = StudentService.class)
public class StudentController
        extends MappedCrudTenantController<Long, Student, StudentMinDto, StudentDto, StudentService>
        implements StudentServiceApi {

    @Autowired
    private StatusWorkflowService workflow;
    @Autowired
    private StudentMapper studentMapper;
    @Autowired
    private eu.isygoit.mapper.EnrollmentMapper enrollmentMapper;

    @Override
    public List<StatusTransitionOptionDto> transitions(@PathVariable("id") Long id) {
        return workflow.studentTransitions(workflowTenant(), id);
    }

    @Override
    public StudentDto transition(@PathVariable("id") Long id, @RequestBody StatusTransitionRequestDto request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String actor = authentication == null ? StatusWorkflowService.SYSTEM_ACTOR : authentication.getName();
        return studentMapper.entityToDto(workflow.transitionStudent(workflowTenant(), id, request, actor));
    }

    @Override
    public List<StatusChangeDto> history(@PathVariable("id") Long id) {
        return workflow.studentHistory(workflowTenant(), id);
    }

    /** Runs in one read-only transaction so the lazy payments and assignments are mapped with the enrollment. */
    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<eu.isygoit.dto.data.EnrollmentDto> enrollments(@PathVariable("id") Long id) {
        return workflow.studentEnrollments(workflowTenant(), id).stream()
                .map(enrollmentMapper::entityToDto)
                .toList();
    }

    private String workflowTenant() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        return tenant;
    }

    /**
     * Active students of the given classes, for pick-lists; tenant taken from the authenticated caller.
     */
    @Override
    public List<eu.isygoit.dto.data.StudentLookupDto> lookupByClasses(List<String> classes) {
        return crudService().lookupByClasses(
                requestContextService().getCurrentContext().getSenderTenant(), classes);
    }

    /**
     * Addresses of all the tenant's students (the dashboard's geographic data), tenant taken from the
     * authenticated caller.
     */
    @Override
    public ResponseEntity<List<AddressMapDto>> getStudentLocations() {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            return ResponseFactory.responseOk(crudService().findLocations(tenant));
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }
}
