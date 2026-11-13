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
import java.util.List;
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

    @Autowired
    private StatusWorkflowService workflow;
    @Autowired
    private EnrollmentMapper enrollmentMapper;

    @Override
    public List<StatusTransitionOptionDto> transitions(@PathVariable("id") Long id) {
        return workflow.enrollmentTransitions(tenant(), id);
    }

    @Override
    public EnrollmentDto transition(@PathVariable("id") Long id, @RequestBody StatusTransitionRequestDto request) {
        return enrollmentMapper.entityToDto(workflow.transitionEnrollment(tenant(), id, request, actor()));
    }

    @Override
    public eu.isygoit.dto.data.BulkTransitionResultDto completeYear(@PathVariable("schoolYear") String schoolYear) {
        return workflow.completeYear(tenant(), schoolYear, actor());
    }

    @Override
    public List<StatusChangeDto> history(@PathVariable("id") Long id) {
        return workflow.enrollmentHistory(tenant(), id);
    }

    private String tenant() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        return tenant;
    }

    private String actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? StatusWorkflowService.SYSTEM_ACTOR : authentication.getName();
    }
}
