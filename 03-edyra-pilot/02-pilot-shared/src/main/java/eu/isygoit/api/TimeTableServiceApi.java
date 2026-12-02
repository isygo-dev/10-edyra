package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface TimeTableServiceApi extends IMappedCrudApi<Long, TimetableMinDto, TimetableDto> {

    @GetMapping("/{id}/validation")
    TimetableValidationDto validate(@PathVariable("id") Long id);

    @GetMapping("/{id}/slots/{slotId}/replacement-candidates")
    List<TimetableReplacementCandidateDto> replacementCandidates(@PathVariable("id") Long id,
                                                                 @PathVariable("slotId") Long slotId);

    @PostMapping("/{id}/replacement-requests")
    TimetableReplacementRequestDto requestReplacement(@PathVariable("id") Long id,
                                                      @RequestBody TimetableReplacementRequestCreateDto request);

    @GetMapping("/{id}/replacement-requests")
    List<TimetableReplacementRequestDto> replacementRequests(@PathVariable("id") Long id);

    @PostMapping("/replacement-requests/{requestId}/approve")
    TimetableReplacementRequestDto approveReplacement(@PathVariable("requestId") Long requestId,
                                                      @RequestBody(required = false)
                                                      TimetableReplacementDecisionDto decision);

    @PostMapping("/replacement-requests/{requestId}/reject")
    TimetableReplacementRequestDto rejectReplacement(@PathVariable("requestId") Long requestId,
                                                     @RequestBody(required = false)
                                                     TimetableReplacementDecisionDto decision);

    @GetMapping("/{id}/history")
    List<TimetableChangeHistoryDto> history(@PathVariable("id") Long id);

    @GetMapping("/{id}/publication-history")
    List<TimetablePublicationDto> publicationHistory(@PathVariable("id") Long id);

    @PostMapping("/plan/generate")
    TimeTablePlanRunDto generatePlan(@Valid @RequestBody TimeTablePlanGenerationRequestDto request);

    @PostMapping("/plan/precheck")
    TimetablePlanPrecheckDto precheckPlan(@Valid @RequestBody TimeTablePlanGenerationRequestDto request);

    @PostMapping("/{id}/plan/reoptimize")
    TimeTablePlanRunDto reoptimizePlan(@PathVariable("id") Long id,
                                       @Valid @RequestBody TimetableReoptimizationRequestDto request);

    @PostMapping("/plan/{runId}/refresh")
    TimeTablePlanRunDto refreshPlan(@PathVariable("runId") Long runId);

    @PostMapping("/plan/{runId}/cancel")
    TimeTablePlanRunDto cancelPlan(@PathVariable("runId") Long runId);

    @GetMapping("/plan/{runId}")
    TimeTablePlanRunDto getPlanRun(@PathVariable("runId") Long runId);

    @GetMapping("/plan/{runId}/timetables")
    List<TimetableDto> planTimetables(@PathVariable("runId") Long runId);

    @GetMapping("/plan/compare")
    TimetablePlanComparisonDto comparePlanRuns(@RequestParam("leftRunId") Long leftRunId,
                                               @RequestParam("rightRunId") Long rightRunId);
}