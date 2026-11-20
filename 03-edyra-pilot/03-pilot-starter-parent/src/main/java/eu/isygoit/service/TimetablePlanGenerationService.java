package eu.isygoit.service;

import eu.isygoit.api.PlanJobServiceApi;
import eu.isygoit.dto.data.PlanJobDto;
import eu.isygoit.dto.data.TimeTablePlanGenerationRequestDto;
import eu.isygoit.dto.data.TimeTablePlanRunDto;
import eu.isygoit.dto.request.PlanningRequest;
import eu.isygoit.dto.request.Task;
import eu.isygoit.dto.response.Assignment;
import eu.isygoit.dto.response.ResourceAssignment;
import eu.isygoit.dto.response.SolveResult;
import eu.isygoit.enums.IEnumJobStatusCode;
import eu.isygoit.enums.IEnumSolverStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.model.*;
import eu.isygoit.repository.SchoolClassRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimeTablePlanRunRepository;
import eu.isygoit.service.impl.TimeTableService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class TimetablePlanGenerationService {

    private static final String TEACHER_ROLE = "teacher";
    private static final String ROOM_ROLE = "room";
    private static final String ESSENTIAL_SUFFIX = "-essential";

    private final TimeTablePlanRunRepository runRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final TimeTableRepository timeTableRepository;
    private final PlanJobServiceApi planJobClientFeignService;
    private final TimeTableService timeTableService;
    private final TimetablePlanRequestFactory requestFactory;
    private final TimetablePlanDiagnosis diagnosis;

    public TimetablePlanGenerationService(TimeTablePlanRunRepository runRepository,
                                          SchoolYearRepository schoolYearRepository,
                                          SchoolClassRepository schoolClassRepository,
                                          TimeTableRepository timeTableRepository,
                                          PlanJobServiceApi planJobClientFeignService,
                                          TimeTableService timeTableService,
                                          TimetablePlanRequestFactory requestFactory,
                                          TimetablePlanDiagnosis diagnosis) {
        this.runRepository = runRepository;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.timeTableRepository = timeTableRepository;
        this.planJobClientFeignService = planJobClientFeignService;
        this.timeTableService = timeTableService;
        this.requestFactory = requestFactory;
        this.diagnosis = diagnosis;
    }

    @Transactional
    public TimeTablePlanRunDto generate(String tenant, TimeTablePlanGenerationRequestDto request) {
        if (request == null || !StringUtils.hasText(request.getSchoolYear())
                || !StringUtils.hasText(request.getClientRef())) {
            throw new TimetablePlanException(HttpStatus.BAD_REQUEST, "request.invalid",
                    "A schoolYear and idempotency clientRef are required.");
        }
        String clientRef = request.getClientRef().trim();
        TimeTablePlanRun existing = runRepository.findByTenantAndClientRef(tenant, clientRef).orElse(null);
        if (existing != null) {
            if (!Objects.equals(existing.getSchoolYear(), request.getSchoolYear().trim())) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "clientRef.conflict",
                        "The clientRef is already associated with a different school year.");
            }
            return toDto(existing);
        }
        return submit(tenant, request, clientRef);
    }

    @Transactional
    public TimeTablePlanRunDto refresh(String tenant, Long runId) {
        TimeTablePlanRun run = runRepository.findByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        if (run.getAppliedAt() != null || run.getResultStatus() != null || isTerminal(run.getStatus())) {
            if (run.getAppliedAt() != null || !"SUCCEEDED".equals(run.getStatus())) {
                return toDto(run);
            }
        }

        ResponseEntity<PlanJobDto> response = planJobClientFeignService.findById(run.getPlanJobId());
        PlanJobDto job = response == null ? null : response.getBody();
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || job == null || job.getStatus() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noJob",
                    "Plan did not return the requested job.");
        }
        run.setStatus(job.getStatus().name());
        run.setMessage(job.getMessage());
        if (job.getStatus() == IEnumJobStatusCode.Types.INFEASIBLE) {
            run.setMessage(explain(() -> diagnosis.infeasible(job, job.getResult()), job.getMessage()));
        } else if (job.getStatus() == IEnumJobStatusCode.Types.FAILED) {
            if (retryEssential(tenant, run, job)) {
                return toDto(runRepository.save(run));
            }
            run.setMessage(explain(() -> diagnosis.failed(job), job.getMessage()));
        } else if (job.getStatus() == IEnumJobStatusCode.Types.SUCCEEDED) {
            SolveResult result = job.getResult();
            if (result == null || result.status() == null) {
                run.setResultStatus("NO_RESULT");
                run.setMessage(explain(() -> diagnosis.noResult(job),
                        "The Plan job completed without a solve result; no drafts were created."));
            } else {
                run.setResultStatus(result.status().name());
                if (usableSolution(result)) {
                    applyResult(tenant, run, job, result);
                } else {
                    run.setMessage(explain(() -> diagnosis.noUsableSolution(job, result),
                            "Plan completed with " + result.status().name() + "; no timetable drafts were created."));
                }
            }
        }
        return toDto(runRepository.save(run));
    }

    @Transactional(readOnly = true)
    public List<TimeTable> findTimetablesForRun(String tenant, Long runId) {
        TimeTablePlanRun run = runRepository.findByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        if (run.getAppliedAt() == null) {
            return List.of();
        }
        return timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, runId);
    }

    private TimeTablePlanRunDto submit(String tenant, TimeTablePlanGenerationRequestDto input, String clientRef) {
        PlanningRequest request = requestFactory.create(tenant, input);
        ResponseEntity<PlanJobDto> response = planJobClientFeignService.submit(request);
        PlanJobDto job = response == null ? null : response.getBody();
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || job == null || job.getId() == null || job.getStatus() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noResponse",
                    "Plan accepted no usable job response.");
        }

        TimeTablePlanRun run = new TimeTablePlanRun();
        run.setTenant(tenant);
        run.setSchoolYear(input.getSchoolYear().trim());
        run.setClientRef(clientRef);
        run.setPlanJobId(job.getId());
        run.setStatus(job.getStatus().name());
        run.setMessage(job.getMessage());
        run.setGeneratedTimetableCount(0);
        return toDto(runRepository.save(run));
    }

    private void applyResult(String tenant, TimeTablePlanRun run, PlanJobDto job, SolveResult result) {
        if (job.getRequest() == null || job.getRequest().meta() == null
                || job.getRequest().tasks().isEmpty()) {
            run.setStatus("APPLY_FAILED");
            run.setMessage(applyFailure("job", job, result, "The Plan job request is unavailable; no drafts were created."));
            return;
        }
        Map<String, Task> tasksById = new HashMap<>();
        job.getRequest().tasks().forEach(task -> tasksById.put(task.id(), task));
        if (result.solution() == null || result.solution().assignments().size() != tasksById.size()
                || !result.solution().unassignedTasks().isEmpty()
                || !result.solution().hardViolations().isEmpty()) {
            run.setStatus("APPLY_FAILED");
            run.setMessage(applyFailure("incomplete", job, result, "The Plan result does not contain every required session; no drafts were created."));
            return;
        }

        SchoolYear year = schoolYearRepository.findByTenantAndCode(tenant, run.getSchoolYear())
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.CONFLICT, "year.gone",
                        "The school year no longer exists."));
        ZoneId zone = ZoneId.of(job.getRequest().meta().timezone());
        Map<String, SchoolClass> classesByCode = new LinkedHashMap<>();
        schoolClassRepository.findByTenantAndSchoolYear(tenant, year.getCode()).stream()
                .filter(schoolClass -> schoolClass.getStatus()
                        == eu.isygoit.enums.IEnumClassStatus.Types.ACTIVE)
                .forEach(schoolClass -> classesByCode.put(normalize(schoolClass.getCode()), schoolClass));

        Map<String, List<TimeTableSlot>> slotsByClass = new LinkedHashMap<>();
        java.util.Set<String> assignedTaskIds = new java.util.HashSet<>();
        for (Assignment assignment : result.solution().assignments()) {
            if (!assignedTaskIds.add(assignment.taskId())) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("duplicate", job, result, "The Plan result contains a duplicate session; no drafts were created."));
                return;
            }
            Task task = tasksById.get(assignment.taskId());
            if (task == null || task.attributes() == null) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("unknownSession", job, result, "The Plan result references an unknown session; no drafts were created."));
                return;
            }
            String teacher = resourceCode(assignment, TEACHER_ROLE, "teacher:");
            String room = resourceCode(assignment, ROOM_ROLE, "room:");
            Object classValue = task.attributes().get("classes");
            if (teacher == null || room == null || !(classValue instanceof List<?> classCodes)
                    || classCodes.isEmpty()) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("missingResource", job, result, "The Plan result is missing a teacher, room, or class; no drafts were created."));
                return;
            }

            if (assignment.start() == null || assignment.end() == null) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("missingTime", job, result, "The Plan result is missing a session time; no drafts were created."));
                return;
            }
            LocalDateTime start = assignment.start().atZone(zone).toLocalDateTime();
            LocalDateTime end = assignment.end().atZone(zone).toLocalDateTime();
            if (!start.toLocalDate().equals(end.toLocalDate()) || !start.isBefore(end)) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("crossesDay", job, result, "The Plan result contains a session crossing a day boundary; no drafts were created."));
                return;
            }
            Integer expectedHeadcount = task.attributes().get("expectedHeadcount") instanceof Number number
                    ? number.intValue() : null;
            String requirementCode = Objects.toString(task.attributes().get("requirementCode"), null);
            String subjectCode = Objects.toString(task.attributes().get("subjectCode"), null);
            String subjectName = Objects.toString(task.attributes().get("subjectName"), task.name());

            for (Object value : classCodes) {
                String classCode = Objects.toString(value, null);
                SchoolClass schoolClass = classesByCode.get(normalize(classCode));
                if (schoolClass == null) {
                    run.setStatus("APPLY_FAILED");
                    run.setMessage(applyFailure("outsideYear", job, result,
                            "The Plan result refers to a class outside the active school year; no drafts were created."));
                    return;
                }
                TimeTableSlot slot = new TimeTableSlot();
                slot.setDayOfWeek(start.getDayOfWeek());
                slot.setWeekPattern("DEFAULT");
                slot.setStartTime(start.toLocalTime().truncatedTo(ChronoUnit.MINUTES));
                slot.setEndTime(end.toLocalTime().truncatedTo(ChronoUnit.MINUTES));
                slot.setStatus(IEnumTimeSlotStatus.Types.SCHEDULED);
                slot.setSubject(subjectCode);
                slot.setTeacher(teacher);
                slot.setRoom(room);
                slot.setTeachingRequirement(requirementCode);
                slot.setExpectedHeadcount(expectedHeadcount);
                slot.setTitle(subjectName);
                slotsByClass.computeIfAbsent(normalize(classCode), ignored -> new ArrayList<>()).add(slot);
            }
        }

        if (slotsByClass.size() != classesByCode.size()
                || !slotsByClass.keySet().containsAll(classesByCode.keySet())) {
            run.setStatus("APPLY_FAILED");
            run.setMessage(applyFailure("notEveryClass", job, result, "The Plan result does not cover every active class; no drafts were created."));
            return;
        }

        for (SchoolClass schoolClass : classesByCode.values()) {
            List<TimeTableSlot> classSlots = slotsByClass.get(normalize(schoolClass.getCode()));
            classSlots.sort(Comparator.comparing(TimeTableSlot::getDayOfWeek)
                    .thenComparing(TimeTableSlot::getStartTime));
            TimeTable timetable = new TimeTable();
            timetable.setTenant(tenant);
            String timetableName = schoolClass.getName() + " - " + year.getName() + " (Plan)";
            timetable.setName(timetableName.substring(0, Math.min(100, timetableName.length())));
            timetable.setSchoolClass(schoolClass.getCode());
            timetable.setPlanningRunId(run.getId());
            timetable.setStartDate(year.getStartDate());
            timetable.setEndDate(year.getEndDate());
            timetable.setStatus(IEnumTimetableStatus.Types.DRAFT);
            timetable.setSlots(classSlots);
            timeTableService.create(tenant, timetable);
        }
        run.setGeneratedTimetableCount(classesByCode.size());
        run.setAppliedAt(Instant.now());
        run.setMessage(simplifiedRetry(job)
                ? explain(() -> diagnosis.simplifiedDone(), "Draft timetables were created from a simplified search.")
                : explain(() -> diagnosis.relaxed(job, result),
                "Draft timetables were created for all active classes."));
    }

    private String resourceCode(Assignment assignment, String role, String prefix) {
        return assignment.resources().stream()
                .filter(resource -> role.equals(resource.role()))
                .map(ResourceAssignment::resourceId)
                .filter(id -> id != null && id.startsWith(prefix))
                .map(id -> id.substring(prefix.length()))
                .findFirst().orElse(null);
    }

    /**
     * The search ended without any timetable (solver UNKNOWN): the full request, with its comfort objective and
     * relaxable rules, may simply be too heavy for the time limit. Once, a simplified request (hard rules only, twice
     * the time) is submitted and the run follows the new job. A job whose request has no objective is already the
     * simplified one: it is never retried.
     *
     * @return {@code true} when the run now follows a new job
     */
    private boolean retryEssential(String tenant, TimeTablePlanRun run, PlanJobDto job) {
        if (!"SOLVER_UNKNOWN".equals(job.getErrorCode())
                || !TimetablePlanRequestFactory.retryable(job.getRequest())) {
            return false;
        }
        try {
            PlanningRequest request = requestFactory.create(tenant, new TimeTablePlanGenerationRequestDto(
                    run.getSchoolYear(), null, run.getClientRef() + ESSENTIAL_SUFFIX), true);
            ResponseEntity<PlanJobDto> response = planJobClientFeignService.submit(request);
            PlanJobDto retry = response == null ? null : response.getBody();
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || retry == null || retry.getId() == null || retry.getStatus() == null) {
                return false;
            }
            run.setPlanJobId(retry.getId());
            run.setStatus(retry.getStatus().name());
            run.setMessage(explain(() -> diagnosis.retried(), retry.getMessage()));
            return true;
        } catch (RuntimeException e) {
            org.slf4j.LoggerFactory.getLogger(TimetablePlanGenerationService.class)
                    .warn("Could not start the simplified Plan request: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Whether the job is the simplified retry started by {@link #retryEssential}.
     */
    private boolean simplifiedRetry(PlanJobDto job) {
        return job.getRequest() != null && job.getRequest().meta() != null
                && job.getRequest().meta().clientRef() != null
                && job.getRequest().meta().clientRef().endsWith(ESSENTIAL_SUFFIX);
    }

    private String applyFailure(String reason, PlanJobDto job, SolveResult result, String fallback) {
        return explain(() -> diagnosis.applyFailed(reason, job, result), fallback);
    }

    /**
     * The explanation of an answer of Plan; never lets a problem of the explanation hide the answer itself.
     */
    private String explain(java.util.function.Supplier<String> explanation, String fallback) {
        try {
            String text = explanation.get();
            if (StringUtils.hasText(text)) {
                return text;
            }
        } catch (RuntimeException e) {
            org.slf4j.LoggerFactory.getLogger(TimetablePlanGenerationService.class)
                    .warn("Could not explain the Plan answer: {}", e.getMessage(), e);
        }
        return fallback;
    }

    private boolean usableSolution(SolveResult result) {
        if (result.solution() == null || result.status() == null) {
            return false;
        }
        return result.status() == IEnumSolverStatus.Types.OPTIMAL
                || result.status() == IEnumSolverStatus.Types.FEASIBLE
                || result.status() == IEnumSolverStatus.Types.STOPPED_FEASIBLE;
    }

    private boolean isTerminal(String status) {
        return IEnumJobStatusCode.Types.SUCCEEDED.name().equals(status)
                || IEnumJobStatusCode.Types.INFEASIBLE.name().equals(status)
                || IEnumJobStatusCode.Types.FAILED.name().equals(status)
                || IEnumJobStatusCode.Types.CANCELLED.name().equals(status)
                || "APPLY_FAILED".equals(status);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private TimeTablePlanRunDto toDto(TimeTablePlanRun run) {
        return TimeTablePlanRunDto.builder()
                .id(run.getId())
                .schoolYear(run.getSchoolYear())
                .clientRef(run.getClientRef())
                .planJobId(run.getPlanJobId())
                .status(run.getStatus())
                .resultStatus(run.getResultStatus())
                .message(run.getMessage())
                .generatedTimetableCount(run.getGeneratedTimetableCount())
                .appliedAt(run.getAppliedAt())
                .build();
    }
}
