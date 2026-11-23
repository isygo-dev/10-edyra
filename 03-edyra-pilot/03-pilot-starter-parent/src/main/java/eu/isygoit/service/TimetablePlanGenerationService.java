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
import eu.isygoit.dto.response.ValidationReportDto;
import eu.isygoit.enums.IEnumJobStatusCode;
import eu.isygoit.enums.IEnumSolverStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.exception.TimetablePlanException;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import eu.isygoit.service.impl.TimeTableService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class TimetablePlanGenerationService {

    private static final String TEACHER_ROLE = "teacher";
    private static final String ROOM_ROLE = "room";
    private static final String ESSENTIAL_SUFFIX = "-essential";
    private static final int LOG_MESSAGE_LENGTH = 300;
    private final TimeTablePlanRunRepository runRepository;
    private final SchoolYearRepository schoolYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final RoomRepository roomRepository;
    private final TeacherRepository teacherRepository;
    private final TimeTableRepository timeTableRepository;
    private final PlanJobServiceApi planJobClientFeignService;
    private final TimeTableService timeTableService;
    private final TimetablePlanRequestFactory requestFactory;
    private final TimetablePlanDiagnosis diagnosis;

    public TimetablePlanGenerationService(TimeTablePlanRunRepository runRepository,
                                          SchoolYearRepository schoolYearRepository,
                                          SchoolClassRepository schoolClassRepository,
                                          RoomRepository roomRepository,
                                          TeacherRepository teacherRepository,
                                          TimeTableRepository timeTableRepository,
                                          PlanJobServiceApi planJobClientFeignService,
                                          TimeTableService timeTableService,
                                          TimetablePlanRequestFactory requestFactory,
                                          TimetablePlanDiagnosis diagnosis) {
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
        // A poll every few seconds: the status is only worth an INFO line when it changes, the body (the whole
        // request and result, over a megabyte for a school) is kept for DEBUG.
        String previousStatus = run.getStatus();
        if (job != null && job.getStatus() != null && !job.getStatus().name().equals(previousStatus)) {
            log.info("Plan job response tenant={} planJobId={} httpStatus={} {}",
                    tenant, run.getPlanJobId(), response.getStatusCode(), describe(job));
        } else {
            log.debug("Plan job response tenant={} planJobId={} httpStatus={} {}",
                    tenant, run.getPlanJobId(), response == null ? null : response.getStatusCode(), describe(job));
        }
        log.trace("Plan job response body planJobId={} body={}", run.getPlanJobId(), job);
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
        PlanningRequest request = validateRequest(requestFactory.create(tenant, input));
        log.info("Submitting timetable planning request to Plan tenant={} clientRef={} {}",
                tenant, clientRef, describe(request));
        log.debug("Timetable planning request clientRef={} request={}", clientRef, request);
        ResponseEntity<PlanJobDto> response = planJobClientFeignService.submit(request);
        PlanJobDto job = response == null ? null : response.getBody();
        log.info("Plan submission response tenant={} clientRef={} httpStatus={} {}",
                tenant, clientRef, response == null ? null : response.getStatusCode(), describe(job));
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
            String language = languageOf(request);
            String details = validationDetails(errors, language);
            if (!StringUtils.hasText(details)) {
                details = translated(language,
                        "Plan rejected the generated timetable request without validation details."
                                + "\n#> How to fix\n- Review the timetable configuration and its referenced classes, teachers, rooms, slots, and constraints, then retry.",
                        "Plan a refusé la requête sans fournir de détail de validation."
                                + "\n#> Comment corriger\n- Vérifiez la configuration et ses classes, enseignants, salles, créneaux et contraintes référencés, puis réessayez.",
                        "رفض Plan طلب إنشاء الجدول دون تفاصيل تحقق."
                                + "\n#> طريقة التصحيح\n- راجع إعداد الجدول والصفوف والمعلمين والقاعات والفترات والقيود المشار إليها، ثم أعد المحاولة.");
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

    private String validationDetails(List<ValidationReportDto.Issue> errors, String language) {
        List<ValidationReportDto.Issue> present = errors.stream().filter(Objects::nonNull).toList();
        if (present.isEmpty()) {
            return null;
        }
        StringBuilder details = new StringBuilder(translated(language,
                "Plan rejected the generated timetable request. Review each error and apply its correction.",
                "Plan a refusé la requête de génération. Examinez chaque erreur et appliquez la correction proposée.",
                "رفض Plan طلب إنشاء الجدول. راجع كل خطأ وطبّق التصحيح المقترح."));
        for (int index = 0; index < present.size(); index++) {
            ValidationReportDto.Issue issue = present.get(index);
            details.append("\n# ").append(translated(language, "Error ", "Erreur ", "الخطأ "))
                    .append(index + 1);
            if (StringUtils.hasText(issue.getCode())) {
                details.append(" — ").append(issue.getCode());
            }
            details.append("\n- ");
            if (StringUtils.hasText(issue.getPath())) {
                details.append(issue.getPath()).append(": ");
            }
            details.append(localizedIssueMessage(language, issue));
            if (StringUtils.hasText(issue.getRemediation())) {
                details.append("\n#> ").append(translated(language, "How to fix", "Comment corriger",
                                "طريقة التصحيح"))
                        .append("\n- ").append(issue.getRemediation());
            }
            if (issue.getArgs() != null && !issue.getArgs().isEmpty()) {
                details.append("\n#> ").append(translated(language, "Plan details",
                                "Détails Plan", "تفاصيل Plan"))
                        .append("\n- ").append(issue.getArgs());
            }
        }
        return details.toString();
    }

    private String localizedIssueMessage(String language, ValidationReportDto.Issue issue) {
        return switch (Objects.toString(issue.getCode(), "")) {
            case "MISSING_REQUIRED_FIELD" -> translated(language, "A required value is missing.",
                    "Une valeur obligatoire est manquante.", "قيمة مطلوبة غير موجودة.");
            case "LIMIT_EXCEEDED" -> translated(language, "The request exceeds a configured Plan service limit.",
                    "La requête dépasse une limite configurée du service Plan.",
                    "يتجاوز الطلب أحد الحدود المهيأة في خدمة Plan.");
            case "UNKNOWN_REFERENCE" -> translated(language, "A referenced item does not exist in the request.",
                    "Un élément référencé n'existe pas dans la requête.",
                    "العنصر المشار إليه غير موجود في الطلب.");
            case "DUPLICATE_ID" -> translated(language, "An identifier is duplicated.",
                    "Un identifiant est utilisé plusieurs fois.", "يوجد معرّف مكرر.");
            case "TIME_NOT_ALIGNED" -> translated(language, "A time point is not aligned to the Plan time grid.",
                    "Un point temporel n'est pas aligné sur la grille de temps Plan.",
                    "إحدى نقاط الوقت غير متوافقة مع شبكة الزمن في Plan.");
            case "TIME_OUT_OF_HORIZON" -> translated(language, "A time point is outside the planning horizon.",
                    "Un point temporel se trouve hors de l'horizon de planification.",
                    "إحدى نقاط الوقت خارج أفق التخطيط.");
            case "INVALID_TIMEZONE" -> translated(language, "The time-zone identifier is invalid.",
                    "L'identifiant du fuseau horaire est invalide.", "معرّف المنطقة الزمنية غير صالح.");
            case "INVALID_HORIZON", "HORIZON_TOO_LARGE" -> translated(language,
                    "The planning horizon is invalid or exceeds its configured limit.",
                    "L'horizon de planification est invalide ou dépasse la limite configurée.",
                    "أفق التخطيط غير صالح أو يتجاوز الحد المهيأ.");
            case "CALENDAR_INVALID" -> translated(language, "A calendar interval or time zone is invalid.",
                    "Un intervalle ou un fuseau horaire du calendrier est invalide.",
                    "إحدى فترات التقويم أو منطقته الزمنية غير صالحة.");
            case "INVALID_DURATION", "DURATION_REQUIRED" -> translated(language,
                    "A task duration is missing or invalid.", "La durée d'une tâche est absente ou invalide.",
                    "مدة إحدى المهام مفقودة أو غير صالحة.");
            case "INVALID_CAPACITY", "INVALID_DEMAND" -> translated(language,
                    "A resource capacity or task demand is invalid.",
                    "La capacité d'une ressource ou la demande d'une tâche est invalide.",
                    "سعة أحد الموارد أو طلب إحدى المهام غير صالح.");
            case "UNKNOWN_SOLVER" -> translated(language, "The selected solver is not available.",
                    "Le solveur sélectionné n'est pas disponible.", "المحلّل المحدد غير متاح.");
            case "ENGINE_UNSUPPORTED_FEATURE", "ENGINE_UNSUPPORTED_CONSTRAINT",
                 "ENGINE_UNSUPPORTED_ENFORCEMENT", "ENGINE_UNSUPPORTED_OBJECTIVE" ->
                    translated(language, "The selected solver does not support a request feature.",
                            "Le solveur sélectionné ne prend pas en charge une fonctionnalité de la requête.",
                            "المحلّل المحدد لا يدعم إحدى ميزات الطلب.");
            case "PRECEDENCE_CYCLE" -> translated(language, "Task precedence links form a cycle.",
                    "Les liens de précédence entre tâches forment un cycle.",
                    "روابط أسبقية المهام تشكّل دورة.");
            case "INVALID_SCOPE" -> translated(language, "A constraint scope is invalid.",
                    "La portée d'une contrainte est invalide.", "نطاق إحدى القواعد غير صالح.");
            case "INVALID_REQUIREMENT" -> translated(language, "A task resource requirement is invalid.",
                    "Une exigence de ressource d'une tâche est invalide.",
                    "متطلب المورد لإحدى المهام غير صالح.");
            case "INVALID_INITIAL_SOLUTION" -> translated(language, "The supplied initial assignment is invalid.",
                    "L'affectation initiale fournie est invalide.",
                    "التعيين الابتدائي المقدم غير صالح.");
            case "UNSUPPORTED_SCHEMA_VERSION" -> translated(language,
                    "The Plan request schema version is not supported.",
                    "La version du schéma de requête Plan n'est pas prise en charge.",
                    "إصدار مخطط طلب Plan غير مدعوم.");
            default -> translated(language, "The Plan request contains an invalid value.",
                    "La requête Plan contient une valeur invalide.",
                    "يحتوي طلب Plan على قيمة غير صالحة.");
        };
    }

    private String translated(String language, String english, String french, String arabic) {
        String normalized = language == null ? "en" : language.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("fr")) {
            return french;
        }
        if (normalized.startsWith("ar")) {
            return arabic;
        }
        return english;
    }

    private String languageOf(PlanningRequest request) {
        return request == null || request.meta() == null ? "en" : request.meta().locale();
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

                teacher = teacherRepository.findByTenantAndCode(tenant, teacher).get().getStaffRef().getFullName();
                room = roomRepository.findByTenantAndCode(tenant, room).get().getName();
                TimeTableSlot slot = TimeTableSlot.builder()
                        .dayOfWeek(start.getDayOfWeek())
                        .weekPattern("DEFAULT")
                        .startTime(start.toLocalTime().truncatedTo(ChronoUnit.MINUTES))
                        .endTime(end.toLocalTime().truncatedTo(ChronoUnit.MINUTES))
                        .status(IEnumTimeSlotStatus.Types.SCHEDULED)
                        .subject(subjectCode)
                        .teacher(teacher)
                        .owner(teacher)
                        .room(room)
                        .location(room)
                        .teachingRequirement(requirementCode)
                        .expectedHeadcount(expectedHeadcount)
                        .title(subjectName.split(" — ", 2)[0].trim())
                        .description(subjectName.split(" — ", 2)[1].trim())
                        .build();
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
            PlanningRequest request = validateRequest(requestFactory.create(tenant,
                    new TimeTablePlanGenerationRequestDto(
                            run.getSchoolYear(), null, run.getClientRef() + ESSENTIAL_SUFFIX), true));
            log.info("Submitting simplified timetable planning request to Plan tenant={} clientRef={} {}",
                    tenant, request.meta() == null ? null : request.meta().clientRef(), describe(request));
            ResponseEntity<PlanJobDto> response = planJobClientFeignService.submit(request);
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
