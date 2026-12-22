package eu.isygoit.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import eu.isygoit.dto.data.*;
import eu.isygoit.dto.request.*;
import eu.isygoit.dto.request.Resource;
import eu.isygoit.dto.response.*;
import eu.isygoit.dto.response.Assignment;
import eu.isygoit.enums.*;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.i18n.service.LocaleService;
import eu.isygoit.model.*;
import eu.isygoit.remote.plan.PlanJobFeignService;
import eu.isygoit.repository.*;
import eu.isygoit.service.impl.TimeTableService;
import eu.isygoit.service.plan.request.PlanGenerationPolicy;
import eu.isygoit.service.plan.request.PlanMode;
import eu.isygoit.service.plan.request.PlanPrecheck;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

@Service
@Slf4j
public class TimetablePlanGenerationService {

    private static final String TEACHER_ROLE = "teacher";
    private static final String ROOM_ROLE = "room";
    private static final int LOG_MESSAGE_LENGTH = 300;
    private static final long UI_STATUS_REFRESH_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(2);
    private static final int MAX_APPLY_ATTEMPTS = 3;
    private static final long ACTIVE_RUN_WINDOW_HOURS = 2;
    private final TimeTablePlanRunRepository runRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final RoomRepository roomRepository;
    private final TeacherRepository teacherRepository;
    private final TimeTableRepository timeTableRepository;
    private final PlanJobFeignService planJobClientFeignService;
    private final TimeTableService timeTableService;
    private final TimetablePlanRequestFactory requestFactory;
    private final TimetablePlanDiagnosis diagnosis;
    private final ObjectMapper objectMapper;
    private final LocaleService localeService;
    private final PlanPrecheck planPrecheck;
    private final Map<RunKey, Long> lastUiStatusFetch = new ConcurrentHashMap<>();
    /**
     * Consecutive failed attempts to apply a Plan result, per run (bounds the refresh retry loop).
     */
    private final Map<RunKey, Integer> applyFailures = new ConcurrentHashMap<>();
    private volatile long planMaxCheckedAt;
    private volatile int planMaxSeconds = PlanGenerationPolicy.MAX_TIME_LIMIT_SECONDS;
    /**
     * Short transaction around the apply step of {@link #refresh}; null (tests) runs it without one.
     */
    private org.springframework.transaction.support.TransactionTemplate transactionTemplate;

    @Autowired
    public TimetablePlanGenerationService(TimeTablePlanRunRepository runRepository,
                                          SchoolYearRepository schoolYearRepository,
                                          SchoolClassRepository schoolClassRepository,
                                          RoomRepository roomRepository,
                                          TeacherRepository teacherRepository,
                                          TimeTableRepository timeTableRepository,
                                          PlanJobFeignService planJobClientFeignService,
                                          TimeTableService timeTableService,
                                          TimetablePlanRequestFactory requestFactory,
                                          TimetablePlanDiagnosis diagnosis,
                                          ObjectMapper objectMapper,
                                          LocaleService localeService,
                                          PlanPrecheck planPrecheck) {
        this.runRepository = runRepository;
        this.schoolYearRepository = schoolYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.roomRepository = roomRepository;
        this.teacherRepository = teacherRepository;
        this.timeTableRepository = timeTableRepository;
        this.planJobClientFeignService = planJobClientFeignService;
        this.timeTableService = timeTableService;
        this.requestFactory = requestFactory;
        this.diagnosis = diagnosis;
        this.objectMapper = objectMapper;
        this.localeService = localeService;
        this.planPrecheck = planPrecheck;
    }

    public TimetablePlanGenerationService(TimeTablePlanRunRepository runRepository,
                                          SchoolYearRepository schoolYearRepository,
                                          SchoolClassRepository schoolClassRepository,
                                          RoomRepository roomRepository,
                                          TeacherRepository teacherRepository,
                                          TimeTableRepository timeTableRepository,
                                          PlanJobFeignService planJobClientFeignService,
                                          TimeTableService timeTableService,
                                          TimetablePlanRequestFactory requestFactory,
                                          TimetablePlanDiagnosis diagnosis,
                                          ObjectMapper objectMapper,
                                          LocaleService localeService) {
        this(runRepository, schoolYearRepository, schoolClassRepository, roomRepository, teacherRepository,
                timeTableRepository, planJobClientFeignService, timeTableService, requestFactory, diagnosis,
                objectMapper, localeService, new PlanPrecheck());
    }

    /**
     * One line for the logs: what identifies the job and where it stands, never its request or result.
     */
    static String describe(PlanJobDto job) {
        if (job == null) {
            return "job=null";
        }
        String message = job.getMessage();
        if (message != null && message.length() > LOG_MESSAGE_LENGTH) {
            message = message.substring(0, LOG_MESSAGE_LENGTH) + "…";
        }
        return "job{id=" + job.getId() + ", code=" + job.getCode() + ", status=" + job.getStatus()
                + ", errorCode=" + job.getErrorCode()
                + ", resultStatus=" + (job.getResult() == null ? null : job.getResult().status())
                + ", submittedAt=" + job.getSubmittedAt() + ", completedAt=" + job.getCompletedAt()
                + ", message=" + message + "}";
    }

    /**
     * One line for the logs: the size of a request instead of the request.
     */
    static String describe(PlanningRequest request) {
        if (request == null) {
            return "request=null";
        }
        return "request{slots=" + size(request.slots()) + ", calendars=" + size(request.calendars())
                + ", resources=" + size(request.resources()) + ", tasks=" + size(request.tasks())
                + ", constraints=" + size(request.constraints()) + ", objectives=" + size(request.objectives()) + "}";
    }

    /**
     * One line for the logs: the verdict of the validation and the codes of its errors.
     */
    static String describe(ValidationReportDto report) {
        if (report == null) {
            return "report=null";
        }
        List<ValidationReportDto.Issue> errors = report.getErrors() == null ? List.of() : report.getErrors();
        List<String> codes = errors.stream().map(ValidationReportDto.Issue::getCode).distinct().limit(10).toList();
        return "report{valid=" + report.isValid() + ", errors=" + errors.size() + codes
                + ", warnings=" + size(report.getWarnings()) + "}";
    }

    private static int size(List<?> list) {
        return list == null ? 0 : list.size();
    }

    /**
     * Keeps on the run what was really submitted (the values of the Plan request, not the ones typed), so the
     * messages shown afterwards repeat the announced parameters.
     */
    private static void recordParameters(TimeTablePlanRun run, PlanningRequest request, String profile,
                                         boolean unlimited) {
        var options = request == null ? null : request.solverOptions();
        run.setMaxTimeSeconds(options == null ? null : options.maxTimeSeconds());
        run.setReproducible(options == null ? null : options.deterministic());
        run.setUnlimitedTime(unlimited);
        run.setGenerationLevel(eu.isygoit.enums.PlanGenerationLevel.ofProfileName(profile).level());
    }

    private static TimetablePlanException forceRequired(Long runId) {
        return new TimetablePlanException(HttpStatus.CONFLICT, "run.cancel.forceRequired",
                "Plan is already computing run " + runId + ": it can only be stopped with a forced cancellation.");
    }

    private static boolean isConflict(RuntimeException failure) {
        return failure instanceof feign.FeignException feign && feign.status() == 409;
    }

    @Autowired(required = false)
    void setTransactionManager(org.springframework.transaction.PlatformTransactionManager transactionManager) {
        this.transactionTemplate = transactionManager == null
                ? null : new org.springframework.transaction.support.TransactionTemplate(transactionManager);
    }

    private List<Map<String, Object>> toJsonList(List<?> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        try {
            return objectMapper.convertValue(values, new TypeReference<>() {
            });
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Could not convert unplanned task data to JSON", exception);
        }
    }

    private List<PlanRunUnplannedTaskDto> unplannedTasks(TimeTablePlanRun run) {
        if (run.getUnplannedJson() == null) {
            return List.of();
        }
        return run.getUnplannedJson().stream().map(item -> {
            Object related = item.get("related");
            List<String> relatedRefs = related instanceof List<?> refs
                    ? refs.stream().map(ref -> {
                if (ref instanceof Map<?, ?> entityRef) {
                    return Objects.toString(entityRef.get("kind"), "entity") + ":"
                            + Objects.toString(entityRef.get("id"), "");
                }
                return Objects.toString(ref, "");
            }).filter(StringUtils::hasText).toList()
                    : List.of();
            return new PlanRunUnplannedTaskDto(
                    Objects.toString(item.get("taskId"), null),
                    Objects.toString(item.get("reasonCode"), null),
                    Objects.toString(item.get("reason"), null),
                    Objects.toString(item.get("suggestion"), null),
                    item.get("forgonePrize") instanceof Number number ? number.longValue() : 0L,
                    relatedRefs);
        }).toList();
    }

    /**
     * The longest search the Plan service accepts (its {@code limits.max-time-seconds}, read from its capabilities and
     * kept five minutes); the usual 3600 s when Plan does not answer. "Unlimited time" means up to this value.
     */
    public int planMaxTimeSeconds() {
        long now = System.nanoTime();
        if (planMaxCheckedAt != 0 && now - planMaxCheckedAt < TimeUnit.MINUTES.toNanos(5)) {
            return planMaxSeconds;
        }
        int seconds = PlanGenerationPolicy.MAX_TIME_LIMIT_SECONDS;
        try {
            ResponseEntity<eu.isygoit.dto.response.CapabilitiesDto> response =
                    planJobClientFeignService.getCapabilities();
            var limits = response == null || response.getBody() == null ? null : response.getBody().getLimits();
            if (limits != null && limits.getMaxTimeSeconds() > 0) {
                seconds = limits.getMaxTimeSeconds();
            }
        } catch (RuntimeException failure) {
            log.warn("Plan capabilities unavailable, unlimited time falls back to {} s: {}", seconds,
                    failure.getMessage());
        }
        planMaxSeconds = seconds;
        planMaxCheckedAt = now;
        return seconds;
    }

    /**
     * "Unlimited time": the search time becomes the maximum of the Plan service.
     */
    private void applyUnlimitedTime(TimeTablePlanGenerationRequestDto input) {
        if (input != null && input.isUnlimited()) {
            input.setMaxTimeSeconds(Math.max(PlanGenerationPolicy.MIN_TIME_LIMIT_SECONDS, planMaxTimeSeconds()));
        }
    }

    @Transactional(readOnly = true)
    public TimetablePlanPrecheckDto precheck(String tenant, TimeTablePlanGenerationRequestDto input) {
        applyUnlimitedTime(input);
        PlanPrecheck.Result result;
        if (input == null) {
            result = planPrecheck.analyze(null, null);
        } else {
            try {
                TimetablePlanRequestFactory.BuiltPlanningRequest builtRequest =
                        requestFactory.createWithProfile(tenant, input, PlanMode.FULL);
                result = planPrecheck.analyze(input.getSchoolYear(), builtRequest.request());
                if (!builtRequest.notes().isEmpty()) {
                    // what the weekly template leaves out (warnings, listed after the errors and before the passes)
                    List<eu.isygoit.dto.data.TimetablePlanPrecheckCheckDto> checks = new ArrayList<>(result.checks());
                    int firstPass = 0;
                    while (firstPass < checks.size() && !"PASS".equals(checks.get(firstPass).severity())) {
                        firstPass++;
                    }
                    checks.addAll(firstPass, builtRequest.notes());
                    result = new PlanPrecheck.Result(result.issues(), checks, result.requestSummary());
                }
            } catch (TimetablePlanException exception) {
                result = new PlanPrecheck.Result(precheckIssues(input.getSchoolYear(), exception), List.of(), null);
            }
        }
        return new TimetablePlanPrecheckDto(
                result.issues().stream().noneMatch(issue -> "ERROR".equals(issue.severity())),
                true, result.issues(), result.checks(), result.requestSummary());
    }

    private List<PlanIssue> precheckIssues(String schoolYear, TimetablePlanException exception) {
        List<TimetablePlanException> errors = exception.getCauses().isEmpty()
                ? List.of(exception) : exception.getCauses().stream()
                .filter(TimetablePlanException.class::isInstance)
                .map(TimetablePlanException.class::cast)
                .toList();
        return errors.stream().map(error -> new PlanIssue(
                error.getCode(),
                "ERROR",
                "REQUEST",
                schoolYear,
                error.getMsgLocale(),
                message(error.getMsgLocale(), error.getArgs().toArray()),
                error.getArgs(),
                "timetable.plan.precheck.fix.review",
                StringUtils.hasText(schoolYear)
                        ? "edyra-pilot/timetable-configuration?schoolYear="
                        + java.net.URLEncoder.encode(schoolYear, java.nio.charset.StandardCharsets.UTF_8)
                        .replace("+", "%20")
                        : null,
                "")).toList();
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
        applyUnlimitedTime(request);
        // one computation per school year at a time: a second run doubles the CPU load on the solver and the two
        // results would overwrite each other's drafts. A stuck run can be released with cancel(), and stops
        // counting after ACTIVE_RUN_WINDOW_HOURS without any update.
        List<TimeTablePlanRun> active = runRepository.findActiveBySchoolYear(tenant, request.getSchoolYear().trim(),
                LocalDateTime.now().minusHours(ACTIVE_RUN_WINDOW_HOURS));
        if (!active.isEmpty()) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "run.alreadyActive",
                    "A timetable computation is already running for this school year (run "
                            + active.get(0).getId() + "). Wait for it or cancel it first.");
        }
        return submit(tenant, request, clientRef);
    }

    /**
     * Cancels a run that is still computing: asks Plan to cancel the job (best effort, a job that is already finished
     * is not an error) and closes the run so it leaves the refresh queue and no longer blocks a new generation.
     */
    @Transactional
    public TimeTablePlanRunDto cancel(String tenant, Long runId) {
        return cancel(tenant, runId, false);
    }

    /**
     * Plan only cancels a job that has not started. A job that is already being solved can only be stopped, and the
     * run is then closed: this is a forced cancellation, refused (409 {@code run.cancel.forceRequired}) unless
     * {@code force} is set, so the screen asks the user for an explicit confirmation first. The solution found so far
     * is dropped: a cancelled run never applies a result.
     */
    @Transactional
    public TimeTablePlanRunDto cancel(String tenant, Long runId, boolean force) {
        TimeTablePlanRun run = runRepository.lockByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        if (run.getAppliedAt() != null || isTerminal(run.getStatus())) {
            return toDto(run);
        }
        boolean running = eu.isygoit.enums.PlanRunStatus.isRunning(run.getStatus());
        if (running && !force) {
            throw forceRequired(runId);
        }
        if (run.getPlanJobId() != null) {
            try {
                if (running) {
                    stopRunningJob(run);
                } else {
                    planJobClientFeignService.cancel(run.getPlanJobId());
                }
            } catch (TimetablePlanException failure) {
                throw failure;
            } catch (RuntimeException failure) {
                if (!force && isConflict(failure)) {
                    // Plan started the job since the last status read: it can only be stopped, with a confirmation
                    throw forceRequired(runId);
                }
                log.warn("Plan job cancel failed tenant={} runId={} planJobId={} force={}: {}", tenant, runId,
                        run.getPlanJobId(), force, failure.toString());
                if (force && !running) {
                    stopQuietly(run);
                }
            }
        }
        run.setStatus(IEnumJobStatusCode.Types.CANCELLED.name());
        run.setMessage("The computation was cancelled.");
        RunKey key = new RunKey(tenant, runId);
        lastUiStatusFetch.remove(key);
        applyFailures.remove(key);
        return toDto(runRepository.save(run));
    }

    /**
     * Asks Plan to stop a running job; a job that finished in the meantime (409) is not an error.
     */
    private void stopRunningJob(TimeTablePlanRun run) {
        try {
            planJobClientFeignService.stop(run.getPlanJobId());
        } catch (RuntimeException failure) {
            if (!isConflict(failure)) {
                throw failure;
            }
        }
    }

    private void stopQuietly(TimeTablePlanRun run) {
        try {
            stopRunningJob(run);
        } catch (RuntimeException failure) {
            log.warn("Plan job stop failed planJobId={}: {}", run.getPlanJobId(), failure.toString());
        }
    }

    @Transactional
    public TimeTablePlanRunDto reoptimize(String tenant, Long timetableId,
                                          TimetableReoptimizationRequestDto request) {
        if (request == null) {
            throw new TimetablePlanException(HttpStatus.BAD_REQUEST, "reoptimization.request.invalid",
                    "A re-optimization request is required.");
        }
        TimeTable sourceTimetable = timeTableRepository.findByTenantAndIdWithSlots(tenant, timetableId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "timetable.notFound",
                        "Timetable not found."));
        if (sourceTimetable.getPlanningRunId() == null) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.source.invalid",
                    "This timetable is not linked to a planning run.");
        }
        TimeTablePlanRun sourceRun = runRepository.findByTenantAndId(tenant, sourceTimetable.getPlanningRunId())
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.source.missing",
                        "The source planning run no longer exists."));
        if (!"SUCCEEDED".equals(sourceRun.getStatus()) || sourceRun.getPlanJobId() == null) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.source.incomplete",
                    "Only a completed planning run can be re-optimized.");
        }

        ResponseEntity<PlanJobDto> sourceResponse =
                planJobClientFeignService.getWithIncludes(sourceRun.getPlanJobId(), "request,result");
        PlanJobDto sourceJob = sourceResponse == null ? null : sourceResponse.getBody();
        if (sourceResponse == null || !sourceResponse.getStatusCode().is2xxSuccessful()
                || sourceJob == null || sourceJob.getRequest() == null || sourceJob.getResult() == null
                || sourceJob.getResult().solution() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "reoptimization.source.result",
                    "Plan did not return the source solution required for re-optimization.");
        }
        if (sourceJob.getRequest().meta() == null || sourceJob.getRequest().meta().timezone() == null
                || sourceJob.getRequest().horizon() == null) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.source.metadata",
                    "The source plan is missing the time-zone or horizon metadata required for re-optimization.");
        }

        Map<String, Assignment> assignmentsByTask = new HashMap<>();
        sourceJob.getResult().solution().assignments()
                .forEach(assignment -> assignmentsByTask.put(assignment.taskId(), assignment));
        List<TimeTable> sourceTimetables =
                timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, sourceRun.getId());
        Set<Long> sourceTimetableIds = new HashSet<>();
        sourceTimetables.forEach(timetable -> sourceTimetableIds.add(timetable.getId()));
        if (!sourceTimetableIds.contains(sourceTimetable.getId())) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.source.membership",
                    "The timetable is not part of its recorded planning run.");
        }

        ZoneId zone = ZoneId.of(sourceJob.getRequest().meta().timezone());
        LocalDate horizonDate = sourceJob.getRequest().horizon().start().atZone(zone).toLocalDate();
        Map<String, InitialAssignment> lockedAssignmentsByTask = new LinkedHashMap<>();
        for (TimeTable timetable : sourceTimetables) {
            boolean outsideSelectedClass = !Objects.equals(timetable.getId(), sourceTimetable.getId());
            for (TimeTableSlot slot : timetable.getSlots() == null ? List.<TimeTableSlot>of() : timetable.getSlots()) {
                if (slot.getStatus() != IEnumTimeSlotStatus.Types.SCHEDULED) {
                    continue;
                }
                if (!outsideSelectedClass && !slot.isLocked()) {
                    continue;
                }
                String taskId = slot.getPlanTaskId();
                Assignment assignment = taskId == null ? null : assignmentsByTask.get(taskId);
                if (assignment == null) {
                    throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.slot.unlinked",
                            "A slot to preserve is not linked to an assignment in the source plan.");
                }
                if (slot.getDayOfWeek() == null || slot.getStartTime() == null
                        || !StringUtils.hasText(slot.getTeacher()) || !StringUtils.hasText(slot.getRoom())) {
                    throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.slot.incomplete",
                            "A slot to preserve is missing its day, time, teacher, or room.");
                }
                LocalDate slotDate = horizonDate.plusDays(slot.getDayOfWeek().getValue() % 7);
                Instant start = LocalDateTime.of(slotDate, slot.getStartTime()).atZone(zone).toInstant();
                List<String> resourceIds = assignment.resources().stream().map(resource -> {
                    if (TEACHER_ROLE.equals(resource.role())) {
                        return "teacher:" + slot.getTeacher();
                    }
                    if (ROOM_ROLE.equals(resource.role())) {
                        return "room:" + slot.getRoom();
                    }
                    return resource.resourceId();
                }).toList();
                InitialAssignment locked = new InitialAssignment(taskId, start, resourceIds, true);
                InitialAssignment previous = lockedAssignmentsByTask.putIfAbsent(taskId, locked);
                if (previous != null && !previous.equals(locked)) {
                    throw new TimetablePlanException(HttpStatus.CONFLICT, "reoptimization.slot.diverged",
                            "Copies of the same lesson in the source run do not have matching assignments.");
                }
            }
        }
        List<InitialAssignment> lockedAssignments = List.copyOf(lockedAssignmentsByTask.values());

        String clientRef = StringUtils.hasText(request.getClientRef())
                ? request.getClientRef().trim() : UUID.randomUUID().toString();
        TimeTablePlanRun existing = runRepository.findByTenantAndClientRef(tenant, clientRef).orElse(null);
        if (existing != null) {
            if (!Objects.equals(existing.getParentRunId(), sourceRun.getId())) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "clientRef.conflict",
                        "The clientRef is already associated with a different source run.");
            }
            return toDto(existing);
        }

        SolveAgainRequest solveAgain = new SolveAgainRequest(
                StringUtils.hasText(request.getProfile()) ? request.getProfile().trim() : sourceRun.getProfile(),
                request.getMaxTimeSeconds(),
                sourceRun.getPlanJobId(),
                lockedAssignments,
                clientRef);
        ResponseEntity<PlanJobDto> response =
                planJobClientFeignService.solveAgain(sourceRun.getPlanJobId(), solveAgain);
        PlanJobDto job = response == null ? null : response.getBody();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || job == null
                || job.getId() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noJob",
                    "Plan did not return the re-optimization job.");
        }

        TimeTablePlanRun run = new TimeTablePlanRun();
        run.setTenant(tenant);
        run.setSchoolYear(sourceRun.getSchoolYear());
        run.setClientRef(clientRef);
        run.setPlanJobId(job.getId());
        run.setStatus(job.getStatus() == null
                ? IEnumJobStatusCode.Types.CREATED.name() : job.getStatus().name());
        run.setMessage(job.getMessage());
        run.setProfile(solveAgain.profile());
        run.setMode(PlanMode.REOPTIMIZE.name());
        run.setScenarioId(job.getScenarioId() == null ? sourceRun.getScenarioId()
                : job.getScenarioId().toString());
        run.setParentRunId(sourceRun.getId());
        run.setResultAvailable(false);
        run.setGeneratedTimetableCount(0);
        run.setStartedAt(job.getStartedAt());
        run.setFinishedAt(job.getCompletedAt());
        run = runRepository.save(run);
        log.info("Submitted timetable re-optimization tenant={} sourceRunId={} runId={} jobId={} lockedSlots={}",
                tenant, sourceRun.getId(), run.getId(), job.getId(), lockedAssignments.size());
        return toDto(run);
    }

    /**
     * Brings the run up to date with its Plan job. The slow remote reads (status, and for a finished job the result and
     * the request) are done FIRST, outside any transaction; only the short apply step runs in a transaction holding the
     * row lock. Previously the lock and a database connection were held across up to three HTTP calls, which stalled
     * the poller, the UI polling and the Kafka event path whenever Plan was slow.
     * <p>
     * Must not be called from inside a surrounding transaction (it would join it and bring the old behaviour back).
     */
    public TimeTablePlanRunDto refresh(String tenant, Long runId) {
        Prefetched prefetched = prefetch(tenant, runId);
        if (transactionTemplate == null) {
            return refreshLocked(tenant, runId, prefetched);
        }
        return transactionTemplate.execute(status -> refreshLocked(tenant, runId, prefetched));
    }

    private Prefetched prefetch(String tenant, Long runId) {
        TimeTablePlanRun run = runRepository.findByTenantAndId(tenant, runId).orElse(null);
        if (run == null || run.getPlanJobId() == null || run.getAppliedAt() != null
                || isTerminal(run.getStatus()) && PlanRunStatus.parse(run.getStatus()) != PlanRunStatus.SUCCEEDED
                || applyFailures.getOrDefault(new RunKey(tenant, runId), 0) >= MAX_APPLY_ATTEMPTS) {
            return null; // nothing to fetch: the locked step decides (and returns early) on its own
        }
        Long jobId = run.getPlanJobId();
        ResponseEntity<PlanJobStatusDto> response = planJobClientFeignService.getStatus(jobId);
        PlanJobStatusDto status = response == null ? null : response.getBody();
        SolveResult result = null;
        PlanningRequest request = null;
        if (status != null && status.status() == IEnumJobStatusCode.Types.SUCCEEDED && status.resultAvailable()) {
            result = getRequiredResult(jobId);
            request = getRequiredRequest(jobId);
        }
        return new Prefetched(jobId, response, result, request);
    }

    private TimeTablePlanRunDto refreshLocked(String tenant, Long runId, Prefetched prefetched) {
        TimeTablePlanRun run = runRepository.lockByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        if (run.getAppliedAt() != null || (isTerminal(run.getStatus())
                && PlanRunStatus.parse(run.getStatus()) != PlanRunStatus.SUCCEEDED)) {
            return toDto(run);
        }
        RunKey applyKey = new RunKey(tenant, runId);
        if (applyFailures.getOrDefault(applyKey, 0) >= MAX_APPLY_ATTEMPTS) {
            // The result could not be applied several times in a row: stop the poller/event retry loop (an exception
            // rolls the whole refresh back, so the status could never be recorded from inside the failing attempt).
            run.setStatus("APPLY_FAILED");
            run.setMessage("The Plan result could not be applied to the timetable after " + MAX_APPLY_ATTEMPTS
                    + " attempts. See the server log for the cause, correct the data and generate again.");
            applyFailures.remove(applyKey);
            lastUiStatusFetch.remove(applyKey);
            return toDto(runRepository.save(run));
        }

        Prefetched fresh = prefetched != null && Objects.equals(prefetched.planJobId(), run.getPlanJobId())
                ? prefetched : null;
        ResponseEntity<PlanJobStatusDto> response = fresh != null
                ? fresh.status() : planJobClientFeignService.getStatus(run.getPlanJobId());
        PlanJobStatusDto status = response == null ? null : response.getBody();
        String previousStatus = run.getStatus();
        if (status != null && status.status() != null && !status.status().name().equals(previousStatus)) {
            log.info("Plan job status tenant={} planJobId={} httpStatus={} status={} resultStatus={} "
                            + "resultAvailable={} errorCode={}",
                    tenant, run.getPlanJobId(), response.getStatusCode(), status.status(), status.resultStatus(),
                    status.resultAvailable(), status.errorCode());
        } else {
            log.debug("Plan job status tenant={} planJobId={} httpStatus={} status={} resultStatus={} "
                            + "resultAvailable={}",
                    tenant, run.getPlanJobId(), response == null ? null : response.getStatusCode(),
                    status == null ? null : status.status(), status == null ? null : status.resultStatus(),
                    status != null && status.resultAvailable());
        }
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || status == null || status.status() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noJob",
                    "Plan did not return the requested job.");
        }
        run.setStatus(status.status().name());
        run.setMessage(status.message());
        run.setResultStatus(status.resultStatus());
        run.setStartedAt(status.startedAt());
        run.setFinishedAt(status.completedAt());
        run.setObjective(status.objective());
        run.setResultAvailable(status.resultAvailable());
        run.setProgressJson(toJsonObject(status.progress()));

        PlanJobDto job = jobFromStatus(status);
        if (status.status() == IEnumJobStatusCode.Types.INFEASIBLE) {
            // the request is needed by the diagnosis (entity names, weekly-capacity facts); without it both are lost
            job = getJobWithIncludes(run.getPlanJobId(), "request,diagnostics", job);
            PlanJobDto infeasibleJob = job;
            run.setMessage(explain(
                    () -> diagnosis.infeasible(infeasibleJob, infeasibleJob.getResult()), status.message()));
        } else if (status.status() == IEnumJobStatusCode.Types.FAILED) {
            if ("SOLVER_UNKNOWN".equals(status.errorCode())) {
                job.setRequest(getRequestIfAvailable(run.getPlanJobId()));
            }
            if (retryEssential(tenant, run, job)) {
                TimeTablePlanRun saved = runRepository.save(run);
                lastUiStatusFetch.remove(new RunKey(tenant, runId));
                return toDto(saved);
            }
            PlanJobDto failedJob = job;
            run.setMessage(explain(() -> diagnosis.failed(failedJob), status.message()));
        } else if (status.status() == IEnumJobStatusCode.Types.SUCCEEDED) {
            if (!status.resultAvailable()) {
                run.setResultStatus("NO_RESULT");
                PlanJobDto noResultJob = job;
                run.setMessage(explain(() -> diagnosis.noResult(noResultJob),
                        message("timetable.plan.diagnosis.noResult.summary")));
            } else {
                SolveResult result = fresh != null && fresh.result() != null
                        ? fresh.result() : getRequiredResult(run.getPlanJobId());
                job.setResult(result);
                job.setRequest(fresh != null && fresh.request() != null
                        ? fresh.request() : getRequiredRequest(run.getPlanJobId()));
                PlanJobDto resultJob = job;
                if (result == null || result.status() == null) {
                    run.setResultStatus("NO_RESULT");
                    run.setMessage(explain(() -> diagnosis.noResult(resultJob),
                            message("timetable.plan.diagnosis.noResult.summary")));
                } else {
                    run.setResultStatus(result.status().name());
                    run.setPlanMetricsJson(toJsonObject(result.metrics()));
                    run.setUnplannedJson(toJsonList(result.solution() == null
                            ? List.of() : result.solution().unassignedTasks()));
                    if (usableSolution(result)) {
                        try {
                            applyResult(tenant, run, resultJob, result);
                            applyFailures.remove(applyKey);
                        } catch (RuntimeException failure) {
                            int attempts = applyFailures.merge(applyKey, 1, Integer::sum);
                            log.error("Applying the Plan result failed tenant={} runId={} planJobId={} attempt={}/{}",
                                    tenant, runId, run.getPlanJobId(), attempts, MAX_APPLY_ATTEMPTS, failure);
                            throw failure; // roll back the partial timetables; the next refresh retries or gives up
                        }
                    } else {
                        run.setMessage(explain(() -> diagnosis.noUsableSolution(resultJob, result),
                                message("timetable.plan.diagnosis.unknown.summary", result.status().name())));
                    }
                }
            }
        }
        TimeTablePlanRun saved = runRepository.save(run);
        RunKey key = new RunKey(tenant, runId);
        if (isTerminal(saved.getStatus())) {
            lastUiStatusFetch.remove(key);
        } else {
            lastUiStatusFetch.put(key, System.nanoTime());
        }
        return toDto(saved);
    }

    // no @Transactional: refresh() manages its own short transaction (see refresh)
    public TimeTablePlanRunDto getRunForUi(String tenant, Long runId) {
        TimeTablePlanRun run = runRepository.findByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        boolean needsTerminalResult = PlanRunStatus.parse(run.getStatus()) == PlanRunStatus.SUCCEEDED
                && run.getAppliedAt() == null;
        if (run.getAppliedAt() != null || (isTerminal(run.getStatus()) && !needsTerminalResult)) {
            lastUiStatusFetch.remove(new RunKey(tenant, runId));
            return toDto(run);
        }
        RunKey key = new RunKey(tenant, runId);
        long now = System.nanoTime();
        AtomicBoolean refreshClaimed = new AtomicBoolean();
        lastUiStatusFetch.compute(key, (ignored, lastFetch) -> {
            if (lastFetch == null || now - lastFetch >= UI_STATUS_REFRESH_INTERVAL_NANOS) {
                refreshClaimed.set(true);
                return now;
            }
            return lastFetch;
        });
        return refreshClaimed.get() ? refresh(tenant, runId) : toDto(run);
    }

    // no @Transactional: refresh() manages its own short transaction (see refresh)
    public void refreshForPlanJobEvent(String tenant, Long planJobId) {
        if (tenant == null || tenant.isBlank() || planJobId == null) {
            log.warn("Ignoring malformed Plan job event tenant={} planJobId={}", tenant, planJobId);
            return;
        }
        runRepository.findByTenantAndPlanJobId(tenant, planJobId)
                .ifPresent(run -> refresh(tenant, run.getId()));
    }

    private PlanJobDto jobFromStatus(PlanJobStatusDto status) {
        PlanJobDto job = new PlanJobDto();
        job.setId(status.id());
        job.setCode(status.code());
        job.setStatus(status.status());
        job.setErrorCode(status.errorCode());
        job.setMessage(status.message());
        return job;
    }

    private PlanJobDto getJobWithIncludes(Long jobId, String includes, PlanJobDto fallback) {
        ResponseEntity<PlanJobDto> response = planJobClientFeignService.getWithIncludes(jobId, includes);
        return response != null && response.getStatusCode().is2xxSuccessful() && response.getBody() != null
                ? response.getBody() : fallback;
    }

    private PlanningRequest getRequestIfAvailable(Long jobId) {
        ResponseEntity<PlanningRequest> response = planJobClientFeignService.getRequest(jobId);
        return response != null && response.getStatusCode().is2xxSuccessful() ? response.getBody() : null;
    }

    private PlanningRequest getRequiredRequest(Long jobId) {
        PlanningRequest request = getRequestIfAvailable(jobId);
        if (request == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noRequest",
                    "Plan did not return the request needed to apply the result.");
        }
        return request;
    }

    private SolveResult getRequiredResult(Long jobId) {
        ResponseEntity<SolveResult> response = planJobClientFeignService.getResult(jobId);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noResult",
                    "Plan did not return the completed solve result.");
        }
        return response.getBody();
    }

    private Map<String, Object> toJsonObject(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.convertValue(value, new TypeReference<>() {
            });
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Could not convert timetable plan run data to JSON", exception);
        }
    }

    private TimeTablePlanRunDto.Progress readProgress(Map<String, Object> json) {
        if (json == null) {
            return null;
        }
        try {
            PlanJobStatusDto.Progress progress = objectMapper.convertValue(json, PlanJobStatusDto.Progress.class);
            return new TimeTablePlanRunDto.Progress(progress.phase(), progress.tier(), progress.solutions(),
                    progress.objective(), progress.bound(), progress.gap(), progress.elapsedMs());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Could not deserialize timetable plan progress", exception);
        }
    }

    public List<TimeTable> findTimetablesForRun(String tenant, Long runId) {
        TimeTablePlanRun run = runRepository.findByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        if (!isTerminal(run.getStatus())) {
            return List.of();
        }
        return timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, runId).stream()
                .filter(timetable -> timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT)
                .toList();
    }

    public List<TimeTable> restoreTimetables(String tenant, Long runId, boolean replaceExisting) {
        TimeTablePlanRun planRun = runRepository.findByTenantAndId(tenant, runId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Timetable Plan run not found."));
        PlanRunStatus status = PlanRunStatus.parse(planRun.getStatus());
        if (status != PlanRunStatus.SUCCEEDED && status != PlanRunStatus.APPLY_FAILED) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.notReady",
                    "This planning run has no completed result to restore.");
        }
        List<TimeTable> currentDrafts = timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, runId)
                .stream().filter(timetable -> timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT).toList();
        if (!currentDrafts.isEmpty() && !replaceExisting) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.confirmReplace",
                    "Draft timetables already exist for this run; explicit replacement confirmation is required.");
        }
        if (planRun.getPlanJobId() == null) {
            throw new TimetablePlanException(HttpStatus.GONE, "plan.result.unavailable",
                    "The historical Plan result is no longer available to restore.");
        }
        ResponseEntity<PlanJobDto> response =
                planJobClientFeignService.getWithIncludes(planRun.getPlanJobId(), "request,result");
        PlanJobDto job = response == null ? null : response.getBody();
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || job == null || job.getRequest() == null || job.getResult() == null
                || !Objects.equals(job.getId(), planRun.getPlanJobId())) {
            throw new TimetablePlanException(HttpStatus.GONE, "plan.result.unavailable",
                    "The historical Plan result is no longer available to restore.");
        }
        if (!usableSolution(job.getResult())) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.notUsable",
                    "The historical Plan result does not contain a complete usable timetable.");
        }

        java.util.function.Supplier<List<TimeTable>> restore = () -> {
            TimeTablePlanRun lockedRun = runRepository.lockByTenantAndId(tenant, runId)
                    .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                            "Timetable Plan run not found."));
            if (!Objects.equals(lockedRun.getPlanJobId(), planRun.getPlanJobId())) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.changed",
                        "The selected planning run changed while its result was being restored.");
            }
            PlanRunStatus lockedStatus = PlanRunStatus.parse(lockedRun.getStatus());
            if (lockedStatus != PlanRunStatus.SUCCEEDED && lockedStatus != PlanRunStatus.APPLY_FAILED) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.notReady",
                        "This planning run has no completed result to restore.");
            }
            List<TimeTable> lockedDrafts =
                    timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, runId).stream()
                            .filter(timetable -> timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT).toList();
            if (!lockedDrafts.isEmpty() && !replaceExisting) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.confirmReplace",
                        "Draft timetables already exist for this run; explicit replacement confirmation is required.");
            }
            applyResult(tenant, lockedRun, job, job.getResult());
            if (lockedRun.getAppliedAt() == null) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.restoreFailed",
                        "The historical Plan result could not be restored.");
            }
            runRepository.save(lockedRun);
            List<TimeTable> restored = timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, runId)
                    .stream().filter(timetable -> timetable.getStatus() == IEnumTimetableStatus.Types.DRAFT)
                    .toList();
            if (restored.isEmpty()) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.restoreFailed",
                        "The historical Plan result did not produce any draft timetables.");
            }
            return restored;
        };
        return transactionTemplate == null ? restore.get() : transactionTemplate.execute(tx -> restore.get());
    }

    @Transactional(readOnly = true)
    public TimetablePlanComparisonDto compare(String tenant, Long leftRunId, Long rightRunId) {
        TimeTablePlanRun leftRun = runRepository.findByTenantAndId(tenant, leftRunId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Left timetable Plan run not found."));
        TimeTablePlanRun rightRun = runRepository.findByTenantAndId(tenant, rightRunId)
                .orElseThrow(() -> new TimetablePlanException(HttpStatus.NOT_FOUND, "run.notFound",
                        "Right timetable Plan run not found."));
        if (leftRun.getPlanJobId() == null || rightRun.getPlanJobId() == null) {
            throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.comparison.jobUnavailable",
                    "Both timetable Plan runs must have a submitted Plan job before they can be compared.");
        }

        ResponseEntity<ScenarioComparison> response = planJobClientFeignService.compare(
                leftRun.getPlanJobId(), rightRun.getPlanJobId());
        ScenarioComparison comparison = response == null ? null : response.getBody();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || comparison == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.comparison.unavailable",
                    "Plan did not return a usable comparison for these timetable runs.");
        }

        PlanningRequest leftRequest = comparisonRequest(leftRun.getPlanJobId());
        PlanningRequest rightRequest = comparisonRequest(rightRun.getPlanJobId());
        Map<String, String> taskLabels = new LinkedHashMap<>();
        Map<String, String> resourceLabels = new LinkedHashMap<>();
        addComparisonLabels(leftRequest, taskLabels, resourceLabels);
        addComparisonLabels(rightRequest, taskLabels, resourceLabels);

        Map<String, List<Map<String, Object>>> qualityBySide = new LinkedHashMap<>();
        qualityBySide.put("left", qualitySummaries(tenant, leftRun.getId()));
        qualityBySide.put("right", qualitySummaries(tenant, rightRun.getId()));
        return new TimetablePlanComparisonDto(comparison, taskLabels, resourceLabels, qualityBySide);
    }

    private PlanningRequest comparisonRequest(Long jobId) {
        ResponseEntity<PlanJobDto> response = planJobClientFeignService.getWithIncludes(jobId, "request");
        PlanJobDto job = response == null ? null : response.getBody();
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || job == null || job.getRequest() == null) {
            throw new TimetablePlanException(HttpStatus.GONE, "plan.comparison.labelsUnavailable",
                    "The planning request is no longer available to resolve comparison labels.");
        }
        return job.getRequest();
    }

    private void addComparisonLabels(PlanningRequest request, Map<String, String> taskLabels,
                                     Map<String, String> resourceLabels) {
        if (request == null) {
            return;
        }
        for (Task task : request.tasks()) {
            Object classLabel = task.attributes().get("classLabel");
            Object subjectName = task.attributes().get("subjectName");
            String label = Stream.of(classLabel, subjectName)
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .filter(StringUtils::hasText)
                    .reduce((first, second) -> first + " - " + second)
                    .orElse(Objects.toString(task.name(), task.id()));
            taskLabels.putIfAbsent(task.id(), label);
        }
        for (Resource resource : request.resources()) {
            if (StringUtils.hasText(resource.name())) {
                resourceLabels.putIfAbsent(resource.id(), resource.name());
            }
        }
    }

    private List<Map<String, Object>> qualitySummaries(String tenant, Long runId) {
        return timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, runId).stream()
                .map(TimeTable::getQualityJson)
                .filter(Objects::nonNull)
                .toList();
    }

    private TimeTablePlanRunDto submit(String tenant, TimeTablePlanGenerationRequestDto input, String clientRef) {
        TimetablePlanRequestFactory.BuiltPlanningRequest builtRequest =
                requestFactory.createWithProfile(tenant, input, PlanMode.FULL);
        List<PlanIssue> precheckIssues = planPrecheck.check(input.getSchoolYear(), builtRequest.request());
        if (precheckIssues.stream().anyMatch(issue -> "ERROR".equals(issue.severity()))) {
            String details = precheckIssues.stream()
                    .map(issue -> issue.message() + " [" + issue.entityCode() + "]")
                    .reduce((first, second) -> first + "\n- " + second)
                    .orElse("The timetable request did not pass the local precheck.");
            throw new TimetablePlanException(HttpStatus.BAD_REQUEST, "precheck.failed",
                    details, details);
        }
        PlanningRequest request = validateRequest(builtRequest.request());
        ResponseEntity<PlanScenarioDto> scenarioResponse = planJobClientFeignService.createScenario(
                new PlanScenarioCreateRequest(clientRef, null, request));
        PlanScenarioDto scenario = scenarioResponse == null ? null : scenarioResponse.getBody();
        if (scenarioResponse == null || !scenarioResponse.getStatusCode().is2xxSuccessful()
                || scenario == null || scenario.id() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noScenarioResponse",
                    "Plan accepted no usable scenario response.");
        }
        log.info("Submitting timetable planning request to Plan tenant={} clientRef={} {}",
                tenant, clientRef, describe(request));
        log.debug("Timetable planning request clientRef={} request={}", clientRef, request);
        ResponseEntity<PlanJobDto> response = planJobClientFeignService.submitScenario(scenario.id(), request);
        PlanJobDto job = response == null ? null : response.getBody();
        log.info("Plan submission response tenant={} clientRef={} httpStatus={} {}",
                tenant, clientRef, response == null ? null : response.getStatusCode(), describe(job));
        if (response == null || !response.getStatusCode().is2xxSuccessful()
                || job == null || job.getId() == null || job.getStatus() == null
                || !Objects.equals(job.getScenarioId(), scenario.id())) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.noResponse",
                    "Plan accepted no usable job response.");
        }

        TimeTablePlanRun run = new TimeTablePlanRun();
        run.setTenant(tenant);
        run.setSchoolYear(input.getSchoolYear().trim());
        run.setClientRef(clientRef);
        run.setPlanJobId(job.getId());
        run.setScenarioId(scenario.id().toString());
        run.setStatus(job.getStatus().name());
        run.setMessage(job.getMessage());
        run.setMode(PlanMode.FULL.name());
        run.setProfile(builtRequest.profile());
        recordParameters(run, request, builtRequest.profile(), input.isUnlimited());
        run.setGeneratedTimetableCount(0);
        return toDto(runRepository.save(run));
    }

    /**
     * Uses Plan's authoritative dry-run validator before a request is stored or queued for solving.
     */
    private PlanningRequest validateRequest(PlanningRequest request) {
        log.info("Submitting timetable planning request to Plan validation clientRef={} {}",
                request.meta() == null ? null : request.meta().clientRef(), describe(request));
        ResponseEntity<ValidationReportDto> response = planJobClientFeignService.validate(request);
        ValidationReportDto report = response == null ? null : response.getBody();
        log.info("Plan validation response clientRef={} httpStatus={} {}",
                request.meta() == null ? null : request.meta().clientRef(),
                response == null ? null : response.getStatusCode(), describe(report));
        log.debug("Plan validation report body={}", report);
        if (response == null || !response.getStatusCode().is2xxSuccessful() || report == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.validationUnavailable",
                    "Plan did not return a usable validation report for the generated timetable request.");
        }
        if (!report.isValid()) {
            List<ValidationReportDto.Issue> errors = report.getErrors() == null ? List.of() : report.getErrors();
            String details = validationDetails(errors, request);
            if (!StringUtils.hasText(details)) {
                details = message(request, "timetable.plan.generation.validation.noDetails");
            }
            throw new TimetablePlanException(HttpStatus.BAD_REQUEST, "request.planValidation",
                    details, details);
        }
        if (report.getNormalizedRequest() == null) {
            throw new TimetablePlanException(HttpStatus.BAD_GATEWAY, "plan.validationUnavailable",
                    "Plan marked the generated timetable request valid but returned no normalized request.");
        }
        return report.getNormalizedRequest();
    }

    private String validationDetails(List<ValidationReportDto.Issue> errors, PlanningRequest request) {
        List<ValidationReportDto.Issue> present = errors.stream().filter(Objects::nonNull).toList();
        if (present.isEmpty()) {
            return null;
        }
        StringBuilder details = new StringBuilder(message(
                request, "timetable.plan.generation.validation.summary"));
        for (int index = 0; index < present.size(); index++) {
            ValidationReportDto.Issue issue = present.get(index);
            details.append("\n# ").append(message(
                    request, "timetable.plan.generation.validation.errorPrefix",
                    String.valueOf(index + 1)));
            if (StringUtils.hasText(issue.getCode())) {
                details.append(" — ").append(issue.getCode());
            }
            details.append("\n- ");
            if (StringUtils.hasText(issue.getPath())) {
                details.append(issue.getPath()).append(": ");
            }
            details.append(localizedIssueMessage(request, issue));
            List<String> related = relatedLabels(request, issue.getRelated());
            if (!related.isEmpty()) {
                details.append("\n#> ").append(message(
                                request, "timetable.plan.generation.validation.related"))
                        .append("\n- ").append(String.join(", ", related));
            }
            if (StringUtils.hasText(issue.getRemediation())) {
                details.append("\n#> ").append(message(
                                request, "timetable.plan.generation.validation.howToFix"))
                        .append("\n- ").append(issue.getRemediation());
            }
            if (issue.getArgs() != null && !issue.getArgs().isEmpty()) {
                details.append("\n#> ").append(message(
                                request, "timetable.plan.generation.validation.planDetails"))
                        .append("\n- ").append(issue.getArgs());
            }
        }
        return details.toString();
    }

    private List<String> relatedLabels(PlanningRequest request, List<eu.isygoit.dto.response.EntityRef> related) {
        if (request == null || related == null || related.isEmpty()) {
            return List.of();
        }
        Map<String, String> labels = new HashMap<>();
        request.tasks().forEach(task -> labels.put("TASK:" + task.id(),
                Objects.toString(task.name(), task.id()) + " (" + task.id() + ")"));
        request.resources().forEach(resource -> labels.put("RESOURCE:" + resource.id(),
                StringUtils.hasText(resource.name()) ? resource.name() + " (" + resource.id() + ")"
                        : resource.id()));
        request.constraints().forEach(constraint -> labels.put("CONSTRAINT:" + constraint.id(), constraint.id()));
        return related.stream().filter(Objects::nonNull)
                .map(reference -> labels.getOrDefault(
                        Objects.toString(reference.kind(), "").toUpperCase(Locale.ROOT) + ":"
                                + Objects.toString(reference.id(), ""),
                        Objects.toString(reference.kind(), "ENTITY") + ":"
                                + Objects.toString(reference.id(), "")))
                .distinct().toList();
    }

    private String localizedIssueMessage(PlanningRequest request, ValidationReportDto.Issue issue) {
        String key = switch (Objects.toString(issue.getCode(), "")) {
            case "MISSING_REQUIRED_FIELD" -> "missingRequired";
            case "LIMIT_EXCEEDED" -> "limitExceeded";
            case "UNKNOWN_REFERENCE" -> "unknownReference";
            case "DUPLICATE_ID" -> "duplicateId";
            case "TIME_NOT_ALIGNED" -> "timeNotAligned";
            case "TIME_OUT_OF_HORIZON" -> "timeOutOfHorizon";
            case "INVALID_TIMEZONE" -> "invalidTimezone";
            case "INVALID_HORIZON", "HORIZON_TOO_LARGE" -> "invalidHorizon";
            case "CALENDAR_INVALID" -> "invalidCalendar";
            case "INVALID_DURATION", "DURATION_REQUIRED" -> "invalidDuration";
            case "INVALID_CAPACITY", "INVALID_DEMAND" -> "invalidCapacity";
            case "UNKNOWN_SOLVER" -> "unknownSolver";
            case "ENGINE_UNSUPPORTED_FEATURE", "ENGINE_UNSUPPORTED_CONSTRAINT",
                 "ENGINE_UNSUPPORTED_ENFORCEMENT", "ENGINE_UNSUPPORTED_OBJECTIVE" -> "unsupportedFeature";
            case "PRECEDENCE_CYCLE" -> "precedenceCycle";
            case "INVALID_SCOPE" -> "invalidScope";
            case "INVALID_REQUIREMENT" -> "invalidRequirement";
            case "INVALID_INITIAL_SOLUTION" -> "invalidInitialSolution";
            case "UNSUPPORTED_SCHEMA_VERSION" -> "unsupportedSchemaVersion";
            default -> "invalidValue";
        };
        return message(request, "timetable.plan.generation.validation.issue." + key);
    }

    private Locale localeOf(PlanningRequest request) {
        String language = request == null || request.meta() == null || !StringUtils.hasText(request.meta().locale())
                ? "en" : request.meta().locale();
        return Locale.forLanguageTag(language.replace('_', '-'));
    }

    private String message(PlanningRequest request, String key, Object... args) {
        return message(localeOf(request), key, args);
    }

    private String message(String key, Object... args) {
        return message(LocaleContextHolder.getLocale(), key, args);
    }

    private String message(Locale locale, String key, Object... args) {
        String pattern = localeService.getMessage(key, locale);
        if (!StringUtils.hasText(pattern) || pattern.equals(key)) {
            pattern = localeService.getMessage(key, Locale.ENGLISH);
        }
        if (!StringUtils.hasText(pattern) || pattern.equals(key)) {
            throw new IllegalStateException("Missing translation for " + key);
        }
        return args == null || args.length == 0 ? pattern : new MessageFormat(pattern, locale).format(args);
    }

    private void applyResult(String tenant, TimeTablePlanRun run, PlanJobDto job, SolveResult result) {
        List<TimeTable> existingTimetables =
                timeTableRepository.findByTenantAndPlanningRunIdWithSlots(tenant, run.getId());
        Map<String, TimeTable> existingDraftsByClass = new HashMap<>();
        for (TimeTable existing : existingTimetables) {
            if (existing.getStatus() != IEnumTimetableStatus.Types.DRAFT
                    || !StringUtils.hasText(existing.getSchoolClass())) {
                continue;
            }
            String classCode = normalize(existing.getSchoolClass());
            if (existingDraftsByClass.putIfAbsent(classCode, existing) != null) {
                throw new TimetablePlanException(HttpStatus.CONFLICT, "plan.result.duplicateDrafts",
                        "Multiple draft timetables exist for the same class and planning run.");
            }
        }
        if (job.getRequest() == null || job.getRequest().meta() == null
                || job.getRequest().tasks().isEmpty()) {
            run.setStatus("APPLY_FAILED");
            run.setMessage(applyFailure("job", job, result));
            return;
        }
        Map<String, Task> tasksById = new HashMap<>();
        job.getRequest().tasks().forEach(task -> tasksById.put(task.id(), task));
        if (result.solution() == null || result.solution().assignments().size() != tasksById.size()
                || !result.solution().unassignedTasks().isEmpty()
                || !result.solution().hardViolations().isEmpty()) {
            run.setStatus("APPLY_FAILED");
            run.setMessage(applyFailure("incomplete", job, result));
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
        Map<String, Teacher> teachersByCode = new HashMap<>();
        teacherRepository.findScheduleCandidatesByTenant(tenant)
                .forEach(teacher -> teachersByCode.put(normalize(teacher.getCode()), teacher));
        Map<String, Room> roomsByCode = new HashMap<>();
        roomRepository.findScheduleCandidatesByTenant(tenant)
                .forEach(room -> roomsByCode.put(normalize(room.getCode()), room));

        Map<String, List<TimeTableSlot>> slotsByClass = new LinkedHashMap<>();
        java.util.Set<String> assignedTaskIds = new java.util.HashSet<>();
        for (Assignment assignment : result.solution().assignments()) {
            if (!assignedTaskIds.add(assignment.taskId())) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("duplicate", job, result));
                return;
            }
            Task task = tasksById.get(assignment.taskId());
            if (task == null || task.attributes() == null) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("unknownSession", job, result));
                return;
            }
            String teacherCode = resourceCode(assignment, TEACHER_ROLE, "teacher:");
            String roomCode = resourceCode(assignment, ROOM_ROLE, "room:");
            Object classValue = task.attributes().get("classes");
            if (teacherCode == null || roomCode == null || !(classValue instanceof List<?> classCodes)
                    || classCodes.isEmpty()) {
                run.setStatus("APPLY_FAILED");
                List<String> missing = new ArrayList<>();
                if (teacherCode == null) missing.add("Teacher");
                if (roomCode == null) missing.add("Room");
                if (classValue == null) missing.add("Class list");
                run.setMessage(applyFailure("missingResource", missing, job, result));
                return;
            }
            Teacher assignedTeacher = teachersByCode.get(normalize(teacherCode));
            Room assignedRoom = roomsByCode.get(normalize(roomCode));
            if (assignedTeacher == null || assignedTeacher.getStaffRef() == null || assignedRoom == null) {
                run.setStatus("APPLY_FAILED");
                List<String> missing = new ArrayList<>();
                if (assignedTeacher == null || assignedTeacher.getStaffRef() == null) {
                    missing.add("Teacher: " + teacherCode);
                }
                if (assignedRoom == null) {
                    missing.add("Room: " + roomCode);
                }
                run.setMessage(applyFailure("missingResource", missing, job, result));
                return;
            }
            String teacherName = assignedTeacher.getStaffRef().getFullName();
            String roomName = assignedRoom.getName();
            if (!StringUtils.hasText(teacherName)) {
                teacherName = teacherCode;
            }
            if (!StringUtils.hasText(roomName)) {
                roomName = roomCode;
            }

            if (assignment.start() == null || assignment.end() == null) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("missingTime", job, result));
                return;
            }
            LocalDateTime start = assignment.start().atZone(zone).toLocalDateTime();
            LocalDateTime end = assignment.end().atZone(zone).toLocalDateTime();
            if (!start.toLocalDate().equals(end.toLocalDate()) || !start.isBefore(end)) {
                run.setStatus("APPLY_FAILED");
                run.setMessage(applyFailure("crossesDay", job, result));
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
                    run.setMessage(applyFailure("outsideYear", List.of("Class: " + classCode), job, result));
                    return;
                }

                TimeTableSlot slot = TimeTableSlot.builder()
                        .dayOfWeek(start.getDayOfWeek())
                        .weekPattern("DEFAULT")
                        .startTime(start.toLocalTime().truncatedTo(ChronoUnit.MINUTES))
                        .endTime(end.toLocalTime().truncatedTo(ChronoUnit.MINUTES))
                        .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                        .subject(subjectCode)
                        .teacher(teacherCode)
                        .owner(teacherName)
                        .room(roomCode)
                        .location(roomName)
                        .teachingRequirement(requirementCode)
                        .expectedHeadcount(expectedHeadcount)
                        .planTaskId(task.id())
                        .locked(false)
                        .source(TimetableSlotSource.SOLVER)
                        .title(subjectName.split(" — ", 2)[0].trim())
                        .description(subjectName.contains(" — ")
                                ? subjectName.split(" — ", 2)[1].trim() : "")
                        .build();
                slotsByClass.computeIfAbsent(normalize(classCode), ignored -> new ArrayList<>()).add(slot);
            }
        }

        if (slotsByClass.size() != classesByCode.size()
                || !slotsByClass.keySet().containsAll(classesByCode.keySet())) {
            run.setStatus("APPLY_FAILED");
            List<String> missing = new ArrayList<>(classesByCode.keySet());
            missing.removeAll(slotsByClass.keySet());
            run.setMessage(applyFailure("notEveryClass", missing.stream().map(c -> "Class: " + c).toList(), job, result));
            return;
        }

        List<TimeTableSlot> runSlots = slotsByClass.values().stream().flatMap(List::stream).toList();
        List<TimeTable> toCreate = new ArrayList<>();
        List<TimeTable> toReplace = new ArrayList<>();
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
            timetable.setScenarioId(run.getScenarioId());
            timetable.setStartDate(year.getStartDate());
            timetable.setEndDate(year.getEndDate());
            timetable.setStatus(IEnumTimetableStatus.Types.DRAFT);
            timetable.setSlots(classSlots);
            timetable.setQualityJson(TimetableQualityService.analyze(
                    classSlots, result, job.getRequest(), schoolClass.getCode(), runSlots));
            TimeTable existing = existingDraftsByClass.get(normalize(schoolClass.getCode()));
            if (existing == null) {
                toCreate.add(timetable);
            } else {
                // replacePlanDraft must still be called one by one to properly clear/rebuild the collections
                timeTableService.replacePlanDraft(tenant, existing, timetable);
            }
        }
        if (!toCreate.isEmpty()) {
            timeTableService.createBatch(tenant, toCreate);
        }
        run.setGeneratedTimetableCount(classesByCode.size());
        run.setStatus(PlanRunStatus.SUCCEEDED.name());
        run.setAppliedAt(Instant.now());
        run.setMessage(simplifiedRetry(run)
                ? explain(() -> diagnosis.simplifiedDone(),
                message("timetable.plan.diagnosis.simplified.done"))
                : explain(() -> diagnosis.relaxed(job, result),
                message("timetable.plan.generation.applied")));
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
        if (PlanMode.REOPTIMIZE.name().equals(run.getMode())
                || !"SOLVER_UNKNOWN".equals(job.getErrorCode())
                || !TimetablePlanRequestFactory.retryable(job.getRequest())) {
            return false;
        }
        try {
            Integer primaryBudgetSeconds = job.getRequest() == null || job.getRequest().solverOptions() == null
                    ? null : job.getRequest().solverOptions().maxTimeSeconds();
            TimeTablePlanGenerationRequestDto retryInput = new TimeTablePlanGenerationRequestDto(
                    run.getSchoolYear(), null, retryClientRef(run, PlanMode.ESSENTIAL));
            retryInput.setMaxTimeSeconds(primaryBudgetSeconds);
            // a primary search longer than the usual cap was an "unlimited" one: keep its budget for the retry
            retryInput.setUnlimitedTime(primaryBudgetSeconds != null
                    && primaryBudgetSeconds > PlanGenerationPolicy.MAX_TIME_LIMIT_SECONDS);
            PlanningRequest request = validateRequest(
                    requestFactory.create(tenant, retryInput, PlanMode.ESSENTIAL));
            log.info("Submitting simplified timetable planning request to Plan tenant={} clientRef={} {}",
                    tenant, request.meta() == null ? null : request.meta().clientRef(), describe(request));
            ResponseEntity<PlanJobDto> response = run.getScenarioId() == null
                    ? planJobClientFeignService.submit(request)
                    : planJobClientFeignService.submitScenario(Long.valueOf(run.getScenarioId()), request);
            PlanJobDto retry = response == null ? null : response.getBody();
            log.info("Simplified Plan submission response tenant={} clientRef={} httpStatus={} {}",
                    tenant, request.meta() == null ? null : request.meta().clientRef(),
                    response == null ? null : response.getStatusCode(), describe(retry));
            if (response == null || !response.getStatusCode().is2xxSuccessful()
                    || retry == null || retry.getId() == null || retry.getStatus() == null) {
                return false;
            }
            run.setPlanJobId(retry.getId());
            run.setStatus(retry.getStatus().name());
            run.setMode(PlanMode.ESSENTIAL.name());
            recordParameters(run, request, run.getProfile(), retryInput.isUnlimited());
            run.setResultStatus(null);
            run.setStartedAt(null);
            run.setFinishedAt(null);
            run.setProgressJson(null);
            run.setPlanMetricsJson(null);
            run.setUnplannedJson(null);
            run.setObjective(null);
            run.setResultAvailable(false);
            run.setAppliedAt(null);
            run.setGeneratedTimetableCount(0);
            run.setMessage(explain(() -> diagnosis.retried(), retry.getMessage()));
            return true;
        } catch (RuntimeException e) {
            org.slf4j.LoggerFactory.getLogger(TimetablePlanGenerationService.class)
                    .warn("Could not start the simplified Plan request: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Whether the run follows the simplified retry started by {@link #retryEssential}.
     */
    private boolean simplifiedRetry(TimeTablePlanRun run) {
        return PlanMode.ESSENTIAL.name().equals(run.getMode());
    }

    private String retryClientRef(TimeTablePlanRun run, PlanMode mode) {
        String identity = "edyra-plan-run:" + run.getId() + ":" + mode.name();
        return UUID.nameUUIDFromBytes(identity.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();
    }

    private String applyFailure(String reason, List<String> context, PlanJobDto job, SolveResult result) {
        Locale locale = job == null ? LocaleContextHolder.getLocale() : localeOf(job.getRequest());
        return explain(() -> diagnosis.applyFailed(reason, job, result, context),
                message(locale, "timetable.plan.diagnosis.apply." + reason));
    }

    private String applyFailure(String reason, PlanJobDto job, SolveResult result) {
        return applyFailure(reason, List.of(), job, result);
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
        return eu.isygoit.enums.PlanRunStatus.isTerminal(status);
    }

    /**
     * The most recent runs of a school year, newest first (light read of the stored rows, no call to Plan).
     */
    @Transactional(readOnly = true)
    public List<TimeTablePlanRunDto> history(String tenant, String schoolYear, int limit) {
        int size = Math.max(1, Math.min(limit, 100));
        return runRepository.findHistory(tenant, schoolYear, org.springframework.data.domain.PageRequest.of(0, size))
                .stream().map(this::toDto).toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private TimeTablePlanRunDto toDto(TimeTablePlanRun run) {
        TimeTablePlanRunDto dto = TimeTablePlanRunDto.builder()
                .id(run.getId())
                .schoolYear(run.getSchoolYear())
                .clientRef(run.getClientRef())
                .planJobId(run.getPlanJobId())
                .status(run.getStatus())
                .resultStatus(run.getResultStatus())
                .message(run.getMessage())
                .generatedTimetableCount(run.getGeneratedTimetableCount())
                .appliedAt(run.getAppliedAt())
                .startedAt(run.getStartedAt())
                .finishedAt(run.getFinishedAt())
                .progress(readProgress(run.getProgressJson()))
                .objective(run.getObjective())
                .metrics(run.getPlanMetricsJson())
                .resultAvailable(run.isResultAvailable())
                .profile(run.getProfile())
                .mode(run.getMode())
                .scenarioId(run.getScenarioId())
                .parentRunId(run.getParentRunId())
                .maxTimeSeconds(run.getMaxTimeSeconds())
                .generationLevel(run.getGenerationLevel())
                .unlimitedTime(run.getUnlimitedTime())
                .reproducible(run.getReproducible())
                .unplannedTasks(unplannedTasks(run))
                .build();
        dto.setCreateDate(run.getCreateDate());
        dto.setUpdateDate(run.getUpdateDate());
        return dto;
    }

    private record Prefetched(Long planJobId, ResponseEntity<PlanJobStatusDto> status, SolveResult result,
                              PlanningRequest request) {
    }

    private record RunKey(String tenant, Long runId) {
    }
}
