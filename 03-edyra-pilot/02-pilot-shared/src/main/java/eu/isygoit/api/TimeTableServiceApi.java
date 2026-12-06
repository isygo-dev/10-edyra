package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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

    /**
     * Cancels a run. A job that Plan is already solving is only stopped with {@code force=true} (the caller asks the
     * user for a confirmation first): without it the answer is a 409 {@code run.cancel.forceRequired}.
     */
    @PostMapping("/plan/{runId}/cancel")
    TimeTablePlanRunDto cancelPlan(@PathVariable("runId") Long runId,
                                   @RequestParam(value = "force", defaultValue = "false") boolean force);

    /**
     * Longest search time, in seconds, the Plan service accepts (what "unlimited time" means).
     */
    @GetMapping("/plan/limits")
    Integer planMaxTimeSeconds();

    @GetMapping("/plan/history")
    List<TimeTablePlanRunDto> planHistory(@RequestParam("schoolYear") String schoolYear,
                                          @RequestParam(value = "limit", defaultValue = "30") int limit);

    @GetMapping("/plan/{runId}")
    TimeTablePlanRunDto getPlanRun(@PathVariable("runId") Long runId);

    @GetMapping("/plan/{runId}/timetables")
    List<TimetableDto> planTimetables(@PathVariable("runId") Long runId);

    @PostMapping("/plan/{runId}/timetables/restore")
    List<TimetableDto> restorePlanTimetables(@PathVariable("runId") Long runId,
                                             @RequestParam(value = "replaceExisting", defaultValue = "false")
                                             boolean replaceExisting);

    @GetMapping("/plan/compare")
    TimetablePlanComparisonDto comparePlanRuns(@RequestParam("leftRunId") Long leftRunId,
                                               @RequestParam("rightRunId") Long rightRunId);
}