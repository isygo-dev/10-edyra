package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.*;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.TimeTableMapper;
import eu.isygoit.mapper.TimetableMinMapper;
import eu.isygoit.model.TimeTable;
import eu.isygoit.service.TimetablePlanGenerationService;
import eu.isygoit.service.TimetablePlanningService;
import eu.isygoit.service.impl.TimeTableService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Validated
@Tag(name = "TimeTable", description = "Endpoints for managing timetables")
@RestController
@RequestMapping(path = "/api/v1/private/timetable")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = TimeTableMapper.class,
        minMapper = TimetableMinMapper.class,
        service = TimeTableService.class)
public class TimeTableController
        extends MappedCrudTenantController<Long, TimeTable, TimetableMinDto, TimetableDto, TimeTableService>
        implements TimeTableServiceApi {

    @Autowired
    private TimetablePlanningService planningService;

    @Autowired
    private TimetablePlanGenerationService planGenerationService;

    @Override
    public TimeTablePlanRunDto generatePlan(@Valid @RequestBody TimeTablePlanGenerationRequestDto request) {
        return planGenerationService.generate(tenant(), request);
    }

    @Override
    public TimetablePlanPrecheckDto precheckPlan(@Valid @RequestBody TimeTablePlanGenerationRequestDto request) {
        return planGenerationService.precheck(tenant(), request);
    }

    @Override
    public TimeTablePlanRunDto reoptimizePlan(@PathVariable("id") Long id,
                                              @Valid @RequestBody TimetableReoptimizationRequestDto request) {
        return planGenerationService.reoptimize(tenant(), id, request);
    }

    @Override
    public TimeTablePlanRunDto refreshPlan(@PathVariable("runId") Long runId) {
        return planGenerationService.refresh(tenant(), runId);
    }

    @Override
    public TimeTablePlanRunDto cancelPlan(@PathVariable("runId") Long runId,
                                          @RequestParam(value = "force", defaultValue = "false") boolean force) {
        return planGenerationService.cancel(tenant(), runId, force);
    }

    @Override
    public Integer planMaxTimeSeconds() {
        return planGenerationService.planMaxTimeSeconds();
    }

    @Override
    public List<TimeTablePlanRunDto> planHistory(@RequestParam("schoolYear") String schoolYear,
                                                 @RequestParam(value = "limit", defaultValue = "30") int limit) {
        return planGenerationService.history(tenant(), schoolYear, limit);
    }

    @Override
    public TimeTablePlanRunDto getPlanRun(@PathVariable("runId") Long runId) {
        return planGenerationService.getRunForUi(tenant(), runId);
    }

    @Override
    public List<TimetableDto> planTimetables(@PathVariable("runId") Long runId) {
        return mapper().listEntityToDto(planGenerationService.findTimetablesForRun(tenant(), runId));
    }

    @Override
    public List<TimetableDto> restorePlanTimetables(@PathVariable("runId") Long runId,
                                                    @RequestParam("replaceExisting") boolean replaceExisting) {
        return mapper().listEntityToDto(planGenerationService.restoreTimetables(tenant(), runId, replaceExisting));
    }

    @Override
    public TimetablePlanComparisonDto comparePlanRuns(Long leftRunId, Long rightRunId) {
        return planGenerationService.compare(tenant(), leftRunId, rightRunId);
    }

    @Override
    public TimetableValidationDto validate(Long id) {
        return planningService.validate(tenant(), id);
    }

    @Override
    public List<TimetableReplacementCandidateDto> replacementCandidates(Long id, Long slotId) {
        return planningService.replacementCandidates(tenant(), id, slotId);
    }

    @Override
    public TimetableReplacementRequestDto requestReplacement(
            Long id, @RequestBody TimetableReplacementRequestCreateDto request) {
        return planningService.requestReplacement(tenant(), id, request, actor());
    }

    @Override
    public List<TimetableReplacementRequestDto> replacementRequests(Long id) {
        return planningService.replacementRequests(tenant(), id);
    }

    @Override
    //@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN', 'PLANNING_MANAGER')")
    public TimetableReplacementRequestDto approveReplacement(
            @PathVariable("requestId") Long requestId,
            @RequestBody(required = false) TimetableReplacementDecisionDto decision) {
        return planningService.approveReplacement(tenant(), requestId, decision, actor());
    }

    @Override
    //@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN', 'PLANNING_MANAGER')")
    public TimetableReplacementRequestDto rejectReplacement(
            @PathVariable("requestId") Long requestId,
            @RequestBody(required = false) TimetableReplacementDecisionDto decision) {
        return planningService.rejectReplacement(tenant(), requestId, decision, actor());
    }

    @Override
    public List<TimetableChangeHistoryDto> history(Long id) {
        return planningService.history(tenant(), id);
    }

    @Override
    public List<TimetablePublicationDto> publicationHistory(Long id) {
        return crudService().publicationHistory(tenant(), id);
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