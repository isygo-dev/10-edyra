package eu.isygoit.controller;

import eu.isygoit.api.PedagogicalServiceApi;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.*;
import eu.isygoit.service.PedagogicalReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Pedagogical review", description = "Institution-approved assessment and aggregate review")
@RequestMapping(path = "/api/v1/private/pedagogy", produces = MediaType.APPLICATION_JSON_VALUE)
//@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN', 'PEDAGOGICAL_MANAGER')")
public class PedagogicalReviewController extends ControllerUtils implements PedagogicalServiceApi {

    private final PedagogicalReviewService service;

    public PedagogicalReviewController(PedagogicalReviewService service) {
        this.service = service;
    }

    @Override
    public List<AcademicGradingPolicyDto> listPolicies() {
        return service.listPolicies(tenant());
    }

    @Override
    public AcademicGradingPolicyDto createPolicy(@RequestBody AcademicGradingPolicyCreateDto request) {
        return service.createPolicy(tenant(), request);
    }

    @Override
    public AcademicGradingPolicyDto submitPolicy(Long id) {
        return service.submitPolicy(tenant(), id, actor());
    }

    @Override
    public AcademicGradingPolicyDto approvePolicy(Long id) {
        return service.approvePolicy(tenant(), id, actor());
    }

    @Override
    public Long createAssessment(@RequestBody PedagogicalAssessmentCreateDto request) {
        return service.createAssessment(tenant(), request);
    }

    @Override
    public List<PedagogicalAssessmentDto> listAssessments(String periodCode, String schoolLevelCode,
                                                          String classCode, String subjectCode) {
        return service.listAssessments(tenant(), periodCode, schoolLevelCode, classCode, subjectCode);
    }

    @Override
    public int recordResults(Long id, @RequestBody AcademicAssessmentResultCreateDto request) {
        return service.recordResults(tenant(), id, request);
    }

    @Override
    public PedagogicalReviewDto review(String periodCode, String schoolLevelCode, String classCode,
                                       String subjectCode, String comparedPeriodCode) {
        return service.review(tenant(), periodCode, schoolLevelCode, classCode, subjectCode, comparedPeriodCode);
    }

    @Override
    public ImprovementActionDto createAction(@RequestBody ImprovementActionCreateDto request) {
        return service.createAction(tenant(), request);
    }

    @Override
    public ImprovementActionDto updateActionStatus(Long id, @RequestBody ImprovementActionStatusUpdateDto request) {
        return service.updateActionStatus(tenant(), id, request);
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
        return authentication == null ? "unknown" : authentication.getName();
    }
}
