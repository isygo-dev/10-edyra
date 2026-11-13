package eu.isygoit.service;

import eu.isygoit.dto.data.StatusChangeDto;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.enums.IEnumStatusChangeReason;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.exception.CodedManagedException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.exception.StatusTransitionException;
import eu.isygoit.model.Assignment;
import eu.isygoit.model.Enrollment;
import eu.isygoit.model.StatusChange;
import eu.isygoit.model.Student;
import eu.isygoit.repository.AssignmentRepository;
import eu.isygoit.repository.EnrollmentRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StatusChangeRepository;
import eu.isygoit.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The status workflow of students and enrollments: the only way to change a status after creation.
 *
 * <p>Rules live in {@link IEnumEnrollmentStatus} and {@link IEnumStudentStatus} (allowed transitions, reasons).
 * This service adds what needs data: the preconditions of a change ("blockers"), the history, and the consequences
 * on the other objects.
 * <ul>
 *   <li><b>Enrollment change</b>: refused unless allowed, justified when a reason is required, and every blocker
 *   is cleared (school year open, no competing registration of the same student that year, a class assigned before
 *   the start). It is recorded, ends the class assignments when the attendance ends, and updates the student
 *   status (an enrollment that starts makes the student {@code ENROLLED}; one that is withdrawn, transferred or
 *   expelled makes the student leave unless another enrollment is still attending). Statuses set by the school
 *   ({@code ON_LEAVE}, {@code SUSPENDED}, {@code BLOCKED}) are never overridden by an enrollment event.</li>
 *   <li><b>Student change</b>: the same checks; a leaving status ({@code WITHDRAWN}, {@code TRANSFERRED_OUT},
 *   {@code EXPELLED}, {@code DECEASED}) also closes every open enrollment of the student.</li>
 * </ul>
 * Changes caused by another change are recorded with the user {@value #SYSTEM_ACTOR}. All methods run in one
 * transaction: a refusal leaves everything untouched. Thread-safe (no state besides the injected collaborators).
 */
@Service
@Transactional
public class StatusWorkflowService {

    /** User recorded for changes caused by another status change. */
    public static final String SYSTEM_ACTOR = "system";

    private static final Set<IEnumAssignmentStatus.Types> LIVE_ASSIGNMENTS =
            Set.of(IEnumAssignmentStatus.Types.PROVISIONAL, IEnumAssignmentStatus.Types.DEFINITIVE);
    private static final Set<IEnumEnrollmentStatus.Types> NEEDS_OPEN_YEAR = Set.of(
            IEnumEnrollmentStatus.Types.ACCEPTED, IEnumEnrollmentStatus.Types.PRE_ENROLLED,
            IEnumEnrollmentStatus.Types.CONFIRMED, IEnumEnrollmentStatus.Types.ACTIVE);
    private static final Set<IEnumEnrollmentStatus.Types> SEAT_HOLDING = Set.of(
            IEnumEnrollmentStatus.Types.PRE_ENROLLED, IEnumEnrollmentStatus.Types.CONFIRMED,
            IEnumEnrollmentStatus.Types.ACTIVE, IEnumEnrollmentStatus.Types.EXCHANGE);
    private static final Set<IEnumEnrollmentStatus.Types> NEEDS_NO_COMPETITOR = Set.of(
            IEnumEnrollmentStatus.Types.PRE_ENROLLED, IEnumEnrollmentStatus.Types.CONFIRMED,
            IEnumEnrollmentStatus.Types.ACTIVE);
    private static final Set<IEnumStudentStatus.Types> LEAVING = Set.of(
            IEnumStudentStatus.Types.WITHDRAWN, IEnumStudentStatus.Types.TRANSFERRED_OUT,
            IEnumStudentStatus.Types.EXPELLED, IEnumStudentStatus.Types.DECEASED);
    private static final Set<IEnumStudentStatus.Types> RETURNING = Set.of(
            IEnumStudentStatus.Types.PROSPECT, IEnumStudentStatus.Types.WITHDRAWN,
            IEnumStudentStatus.Types.TRANSFERRED_OUT, IEnumStudentStatus.Types.ALUMNI);

    private final EnrollmentRepository enrollments;
    private final StudentRepository students;
    private final AssignmentRepository assignments;
    private final SchoolYearRepository years;
    private final StatusChangeRepository history;
    private final Clock clock;

    @Autowired
    public StatusWorkflowService(EnrollmentRepository enrollments, StudentRepository students,
                                 AssignmentRepository assignments, SchoolYearRepository years,
                                 StatusChangeRepository history) {
        this(enrollments, students, assignments, years, history, Clock.systemDefaultZone());
    }

    StatusWorkflowService(EnrollmentRepository enrollments, StudentRepository students,
                          AssignmentRepository assignments, SchoolYearRepository years,
                          StatusChangeRepository history, Clock clock) {
        this.enrollments = enrollments;
        this.students = students;
        this.assignments = assignments;
        this.years = years;
        this.history = history;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ enrollment

    /** The statuses the enrollment may move to, each with its current blockers. */
    @Transactional(readOnly = true)
    public List<StatusTransitionOptionDto> enrollmentTransitions(String tenant, Long id) {
        Enrollment enrollment = enrollment(tenant, id);
        return IEnumEnrollmentStatus.nextStatuses(enrollment.getStatus()).stream()
                .map(target -> StatusTransitionOptionDto.builder()
                        .status(target.name())
                        .reasonRequired(IEnumEnrollmentStatus.requiresReason(target))
                        .blockers(enrollmentBlockers(tenant, enrollment, target))
                        .build())
                .toList();
    }

    /** Moves the enrollment to the requested status; refuses with a coded reason when it cannot. */
    public Enrollment transitionEnrollment(String tenant, Long id, StatusTransitionRequestDto request, String actor) {
        Enrollment enrollment = enrollment(tenant, id);
        IEnumEnrollmentStatus.Types target = parse(IEnumEnrollmentStatus.Types.class, request);
        IEnumEnrollmentStatus.Types current = enrollment.getStatus();
        if (!IEnumEnrollmentStatus.canTransition(current, target)) {
            throw StatusTransitionException.refused("notAllowed",
                    "Enrollment status change " + current + " -> " + target + " is not allowed",
                    translated("enrollment.status.", current), translated("enrollment.status.", target));
        }
        requireReason(IEnumEnrollmentStatus.requiresReason(target), request, "enrollment.status.", target);
        List<String> blockers = enrollmentBlockers(tenant, enrollment, target);
        if (!blockers.isEmpty()) {
            throw StatusTransitionException.refused("blocked",
                    "Enrollment status change to " + target + " is blocked: " + blockers,
                    translated("status.blocker.", blockers.get(0)));
        }
        applyEnrollmentStatus(tenant, enrollment, target, request.getReason(), request.getComment(),
                effectiveDate(request), actor, true);
        return enrollment;
    }

    /**
     * End of school year: completes every attending enrollment of the year. Each enrollment goes through the same
     * rules as a single change; the ones that are blocked are reported and left untouched, so one problem never
     * stops the others.
     */
    public eu.isygoit.dto.data.BulkTransitionResultDto completeYear(String tenant, String schoolYear, String actor) {
        List<Enrollment> attending = enrollments.findOfYearWithStatus(tenant, schoolYear,
                java.util.Arrays.stream(IEnumEnrollmentStatus.Types.values())
                        .filter(IEnumEnrollmentStatus::isAttending).toList());
        StatusTransitionRequestDto request = StatusTransitionRequestDto.builder()
                .toStatus(IEnumEnrollmentStatus.Types.COMPLETED.name())
                .effectiveDate(LocalDate.now(clock))
                .build();
        int done = 0;
        List<String> skipped = new java.util.ArrayList<>();
        for (Enrollment enrollment : attending) {
            // the enrollment's own code is its registration number
            String label = enrollment.getCode();
            if (!IEnumEnrollmentStatus.canTransition(enrollment.getStatus(), IEnumEnrollmentStatus.Types.COMPLETED)) {
                skipped.add(label + ": notAllowed");
                continue;
            }
            List<String> blockers = enrollmentBlockers(tenant, enrollment, IEnumEnrollmentStatus.Types.COMPLETED);
            if (!blockers.isEmpty()) {
                skipped.add(label + ": " + blockers.get(0));
                continue;
            }
            applyEnrollmentStatus(tenant, enrollment, IEnumEnrollmentStatus.Types.COMPLETED, null,
                    request.getComment(), effectiveDate(request), actor, true);
            done++;
        }
        return eu.isygoit.dto.data.BulkTransitionResultDto.builder()
                .done(done).skipped(skipped.size()).skippedDetails(skipped).build();
    }

    @Transactional(readOnly = true)
    public List<StatusChangeDto> enrollmentHistory(String tenant, Long id) {
        Enrollment enrollment = enrollment(tenant, id);
        return history.findHistory(tenant, StatusChange.ENROLLMENT, enrollment.getCode()).stream()
                .map(StatusWorkflowService::toDto).toList();
    }

    /** Codes of the conditions that currently prevent the enrollment from moving to {@code target}. */
    List<String> enrollmentBlockers(String tenant, Enrollment enrollment, IEnumEnrollmentStatus.Types target) {
        List<String> blockers = new ArrayList<>();
        if (NEEDS_OPEN_YEAR.contains(target) && StringUtils.hasText(enrollment.getSchoolYear())) {
            years.findByTenantAndCode(tenant, enrollment.getSchoolYear())
                    .filter(year -> year.getStatus() != IEnumSchoolYearStatus.Type.OPEN)
                    .ifPresent(year -> blockers.add("year.notOpen"));
        }
        if (NEEDS_NO_COMPETITOR.contains(target) && StringUtils.hasText(enrollment.getStudent())) {
            boolean competitor = enrollments.findAllOfStudent(tenant, enrollment.getStudent()).stream()
                    .filter(other -> !other.getId().equals(enrollment.getId()))
                    .filter(other -> java.util.Objects.equals(other.getSchoolYear(), enrollment.getSchoolYear()))
                    .anyMatch(other -> SEAT_HOLDING.contains(other.getStatus()));
            if (competitor) {
                blockers.add("enrollment.conflict");
            }
        }
        if (target == IEnumEnrollmentStatus.Types.ACTIVE && enrollment.getId() != null
                && assignments.findOfEnrollmentWithStatus(tenant, enrollment.getId(), LIVE_ASSIGNMENTS).isEmpty()) {
            blockers.add("assignment.missing");
        }
        return blockers;
    }

    // ------------------------------------------------------------------ student

    /** The statuses the student may move to, each with its current blockers. */
    @Transactional(readOnly = true)
    public List<StatusTransitionOptionDto> studentTransitions(String tenant, Long id) {
        Student student = student(tenant, id);
        return IEnumStudentStatus.nextStatuses(student.getStatus()).stream()
                .map(target -> StatusTransitionOptionDto.builder()
                        .status(target.name())
                        .reasonRequired(IEnumStudentStatus.requiresReason(target))
                        .blockers(studentBlockers(tenant, student, target))
                        .build())
                .toList();
    }

    /** Moves the student to the requested status; a leaving status also closes the open enrollments. */
    public Student transitionStudent(String tenant, Long id, StatusTransitionRequestDto request, String actor) {
        Student student = student(tenant, id);
        IEnumStudentStatus.Types target = parse(IEnumStudentStatus.Types.class, request);
        IEnumStudentStatus.Types current = student.getStatus();
        if (!IEnumStudentStatus.canTransition(current, target)) {
            throw StatusTransitionException.refused("notAllowed",
                    "Student status change " + current + " -> " + target + " is not allowed",
                    translated("student.status.", current), translated("student.status.", target));
        }
        requireReason(IEnumStudentStatus.requiresReason(target), request, "student.status.", target);
        List<String> blockers = studentBlockers(tenant, student, target);
        if (!blockers.isEmpty()) {
            throw StatusTransitionException.refused("blocked",
                    "Student status change to " + target + " is blocked: " + blockers,
                    translated("status.blocker.", blockers.get(0)));
        }
        LocalDate effective = effectiveDate(request);
        changeStudentStatus(tenant, student, target, request.getReason(), request.getComment(), effective, actor);
        if (LEAVING.contains(target)) {
            closeOpenEnrollments(tenant, student, target, request.getReason(), request.getComment(), effective);
        }
        return student;
    }

    @Transactional(readOnly = true)
    public List<StatusChangeDto> studentHistory(String tenant, Long id) {
        Student student = student(tenant, id);
        return history.findHistory(tenant, StatusChange.STUDENT, student.getCode()).stream()
                .map(StatusWorkflowService::toDto).toList();
    }

    List<String> studentBlockers(String tenant, Student student, IEnumStudentStatus.Types target) {
        List<String> blockers = new ArrayList<>();
        boolean attending = enrollments.findAllOfStudent(tenant, student.getCode()).stream()
                .anyMatch(enrollment -> IEnumEnrollmentStatus.isAttending(enrollment.getStatus()));
        if (target == IEnumStudentStatus.Types.ENROLLED && !attending) {
            blockers.add("student.noAttendingEnrollment");
        }
        if (target == IEnumStudentStatus.Types.ALUMNI && attending) {
            blockers.add("student.stillAttending");
        }
        return blockers;
    }

    // ------------------------------------------------------------------ side effects

    private void applyEnrollmentStatus(String tenant, Enrollment enrollment, IEnumEnrollmentStatus.Types target,
                                       IEnumStatusChangeReason.Types reason, String comment, LocalDate effective,
                                       String actor, boolean syncStudent) {
        IEnumEnrollmentStatus.Types previous = enrollment.getStatus();
        enrollment.setStatus(target);
        enrollments.save(enrollment);
        record(tenant, StatusChange.ENROLLMENT, enrollment.getCode(), previous == null ? null : previous.name(),
                target.name(), reason, comment, effective, actor);
        if (IEnumEnrollmentStatus.endsAttendance(target) && enrollment.getId() != null) {
            for (Assignment assignment : assignments.findOfEnrollmentWithStatus(
                    tenant, enrollment.getId(), LIVE_ASSIGNMENTS)) {
                assignment.setStatus(IEnumAssignmentStatus.Types.ENDED);
                if (assignment.getEndDate() == null) {
                    assignment.setEndDate(effective);
                }
                assignments.save(assignment);
            }
        }
        if (syncStudent) {
            syncStudent(tenant, enrollment, target, reason, comment, effective);
        }
    }

    /** The student status that follows an enrollment event; statuses set by the school are respected. */
    private void syncStudent(String tenant, Enrollment enrollment, IEnumEnrollmentStatus.Types target,
                             IEnumStatusChangeReason.Types reason, String comment, LocalDate effective) {
        if (!StringUtils.hasText(enrollment.getStudent())) {
            return;
        }
        Optional<Student> found = students.findForWorkflowByCode(tenant, enrollment.getStudent());
        if (found.isEmpty()) {
            return;
        }
        Student student = found.get();
        IEnumStudentStatus.Types current = student.getStatus();
        IEnumStudentStatus.Types next = studentStatusAfter(tenant, student, enrollment, target);
        if (next == null || next == current) {
            return;
        }
        if (IEnumStudentStatus.MANUAL_HOLDS.contains(current) && next != IEnumStudentStatus.Types.EXPELLED) {
            return;
        }
        changeStudentStatus(tenant, student, next, reason,
                StringUtils.hasText(comment) ? comment : "Enrollment " + enrollment.getCode() + " -> " + target,
                effective, SYSTEM_ACTOR);
    }

    private IEnumStudentStatus.Types studentStatusAfter(String tenant, Student student, Enrollment enrollment,
                                                        IEnumEnrollmentStatus.Types target) {
        IEnumStudentStatus.Types current = student.getStatus();
        switch (target) {
            case APPLICATION, UNDER_REVIEW, WAITING_LIST, ACCEPTED, PRE_ENROLLED, CONFIRMED:
                return RETURNING.contains(current) ? IEnumStudentStatus.Types.CANDIDATE : null;
            case ACTIVE, EXCHANGE:
                return IEnumStudentStatus.Types.ENROLLED;
            case TRANSFERRED:
                return stillAttendingElsewhere(tenant, enrollment) ? null : IEnumStudentStatus.Types.TRANSFERRED_OUT;
            case WITHDRAWN:
                return stillAttendingElsewhere(tenant, enrollment) ? null : IEnumStudentStatus.Types.WITHDRAWN;
            case EXPELLED:
                return IEnumStudentStatus.Types.EXPELLED;
            default:
                return null;
        }
    }

    private boolean stillAttendingElsewhere(String tenant, Enrollment enrollment) {
        return enrollments.findAllOfStudent(tenant, enrollment.getStudent()).stream()
                .filter(other -> !other.getId().equals(enrollment.getId()))
                .anyMatch(other -> IEnumEnrollmentStatus.isAttending(other.getStatus()));
    }

    private void changeStudentStatus(String tenant, Student student, IEnumStudentStatus.Types target,
                                     IEnumStatusChangeReason.Types reason, String comment, LocalDate effective,
                                     String actor) {
        IEnumStudentStatus.Types previous = student.getStatus();
        student.setStatus(target);
        students.save(student);
        record(tenant, StatusChange.STUDENT, student.getCode(), previous == null ? null : previous.name(),
                target.name(), reason, comment, effective, actor);
    }

    /** A student who leaves ends their open enrollments: attending ones with the matching exit, others cancelled. */
    private void closeOpenEnrollments(String tenant, Student student, IEnumStudentStatus.Types leaving,
                                      IEnumStatusChangeReason.Types reason, String comment, LocalDate effective) {
        for (Enrollment enrollment : enrollments.findAllOfStudent(tenant, student.getCode())) {
            IEnumEnrollmentStatus.Types status = enrollment.getStatus();
            if (!IEnumEnrollmentStatus.isOpen(status) && !IEnumEnrollmentStatus.isAttending(status)) {
                continue;
            }
            IEnumEnrollmentStatus.Types closing = IEnumEnrollmentStatus.isAttending(status)
                    ? switch (leaving) {
                case EXPELLED -> IEnumEnrollmentStatus.Types.EXPELLED;
                case TRANSFERRED_OUT -> IEnumEnrollmentStatus.Types.TRANSFERRED;
                default -> IEnumEnrollmentStatus.Types.WITHDRAWN;
            }
                    : IEnumEnrollmentStatus.Types.CANCELLED;
            applyEnrollmentStatus(tenant, enrollment, closing, reason, comment, effective, SYSTEM_ACTOR, false);
        }
    }

    // ------------------------------------------------------------------ helpers

    private void record(String tenant, String type, String ref, String from, String to,
                        IEnumStatusChangeReason.Types reason, String comment, LocalDate effective, String actor) {
        history.save(StatusChange.builder()
                .tenant(tenant)
                .subjectType(type)
                .subjectRef(ref)
                .fromStatus(from)
                .toStatus(to)
                .reason(reason)
                .comment(StringUtils.hasText(comment) ? truncate(comment.trim(), 500) : null)
                .effectiveDate(effective)
                .changedBy(StringUtils.hasText(actor) ? actor : SYSTEM_ACTOR)
                .changedAt(Instant.now(clock))
                .build());
    }

    private static String truncate(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max);
    }

    private LocalDate effectiveDate(StatusTransitionRequestDto request) {
        return request.getEffectiveDate() != null ? request.getEffectiveDate() : LocalDate.now(clock);
    }

    private static <E extends Enum<E>> E parse(Class<E> type, StatusTransitionRequestDto request) {
        if (request == null || !StringUtils.hasText(request.getToStatus())) {
            throw StatusTransitionException.refused("statusRequired", "The target status is required");
        }
        try {
            return Enum.valueOf(type, request.getToStatus().trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            throw StatusTransitionException.refused("unknownStatus",
                    "Unknown status " + request.getToStatus(), request.getToStatus());
        }
    }

    private static void requireReason(boolean required, StatusTransitionRequestDto request, String prefix,
                                      Enum<?> target) {
        if (required && request.getReason() == null) {
            throw StatusTransitionException.refused("reasonRequired",
                    "A reason is required to move to " + target, translated(prefix, target));
        }
    }

    /** Message argument translated by the exception handler from the service bundle. */
    private static String translated(String prefix, Object suffix) {
        return CodedManagedException.TRANSLATED_ARG_PREFIX + prefix + (suffix == null ? "NONE" : suffix);
    }

    private Enrollment enrollment(String tenant, Long id) {
        return enrollments.findForWorkflow(tenant, id)
                .orElseThrow(() -> new ObjectNotFoundException("enrollment with id: " + id));
    }

    /** Every enrollment of the student, most recent registration first. */
    @Transactional(readOnly = true)
    public List<Enrollment> studentEnrollments(String tenant, Long id) {
        Student student = student(tenant, id);
        return enrollments.findAllOfStudent(tenant, student.getCode()).stream()
                .sorted(java.util.Comparator.comparing(Enrollment::getRegistrationDate,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .toList();
    }

    private Student student(String tenant, Long id) {
        return students.findForWorkflow(tenant, id)
                .orElseThrow(() -> new ObjectNotFoundException("student with id: " + id));
    }

    private static StatusChangeDto toDto(StatusChange change) {
        return StatusChangeDto.builder()
                .id(change.getId())
                .subjectType(change.getSubjectType())
                .subjectCode(change.getSubjectRef())
                .fromStatus(change.getFromStatus())
                .toStatus(change.getToStatus())
                .reason(change.getReason())
                .comment(change.getComment())
                .effectiveDate(change.getEffectiveDate())
                .changedBy(change.getChangedBy())
                .changedAt(change.getChangedAt())
                .build();
    }
}
