package eu.isygoit.service;

import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.enums.IEnumStatusChangeReason;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.exception.StatusTransitionException;
import eu.isygoit.model.Assignment;
import eu.isygoit.model.Enrollment;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.StatusChange;
import eu.isygoit.model.Student;
import eu.isygoit.repository.AssignmentRepository;
import eu.isygoit.repository.EnrollmentRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StatusChangeRepository;
import eu.isygoit.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatusWorkflowServiceTest {

    private static final String TENANT = "acme";
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 13);

    private EnrollmentRepository enrollments;
    private StudentRepository students;
    private AssignmentRepository assignments;
    private SchoolYearRepository years;
    private StatusChangeRepository history;
    private StatusWorkflowService service;

    private Student student;
    private Enrollment enrollment;
    private final List<Enrollment> studentEnrollments = new ArrayList<>();

    @BeforeEach
    void setUp() {
        enrollments = mock(EnrollmentRepository.class);
        students = mock(StudentRepository.class);
        assignments = mock(AssignmentRepository.class);
        years = mock(SchoolYearRepository.class);
        history = mock(StatusChangeRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-11-13T09:00:00Z"), ZoneOffset.UTC);
        service = new StatusWorkflowService(enrollments, students, assignments, years, history, clock);

        student = Student.builder().id(1L).code("STU1").status(IEnumStudentStatus.Types.CANDIDATE).build();
        enrollment = enrollment(10L, "REG-1", IEnumEnrollmentStatus.Types.CONFIRMED);
        studentEnrollments.clear();
        studentEnrollments.add(enrollment);

        SchoolYear open = new SchoolYear();
        open.setStatus(IEnumSchoolYearStatus.Type.OPEN);
        when(years.findByTenantAndCode(TENANT, "SY2026")).thenReturn(Optional.of(open));
        when(enrollments.findForWorkflow(TENANT, 10L)).thenReturn(Optional.of(enrollment));
        when(enrollments.findAllOfStudent(TENANT, "STU1")).thenReturn(studentEnrollments);
        when(students.findForWorkflow(TENANT, 1L)).thenReturn(Optional.of(student));
        when(students.findForWorkflowByCode(TENANT, "STU1")).thenReturn(Optional.of(student));
        when(assignments.findOfEnrollmentWithStatus(eq(TENANT), anyLong(), anyCollection())).thenReturn(List.of());
    }

    private static Enrollment enrollment(Long id, String code, IEnumEnrollmentStatus.Types status) {
        return Enrollment.builder().id(id).code(code).student("STU1").schoolYear("SY2026").status(status).build();
    }

    private static StatusTransitionRequestDto request(String to) {
        return StatusTransitionRequestDto.builder().toStatus(to).build();
    }

    private static StatusTransitionRequestDto request(String to, IEnumStatusChangeReason.Types reason) {
        return StatusTransitionRequestDto.builder().toStatus(to).reason(reason).build();
    }

    private List<StatusChange> recorded(int expected) {
        ArgumentCaptor<StatusChange> captor = ArgumentCaptor.forClass(StatusChange.class);
        verify(history, times(expected)).save(captor.capture());
        return captor.getAllValues();
    }

    private static String code(RuntimeException failure) {
        return ((StatusTransitionException) failure).getCode();
    }

    @Test
    void aTransitionTheGraphForbidsIsRefused() {
        RuntimeException failure = assertThrows(StatusTransitionException.class,
                () -> service.transitionEnrollment(TENANT, 10L, request("COMPLETED"), "alice"));

        assertEquals("notAllowed", code(failure));
    }

    @Test
    void anUnknownTargetIsRefused() {
        assertEquals("unknownStatus", code(assertThrows(StatusTransitionException.class,
                () -> service.transitionEnrollment(TENANT, 10L, request("NOPE"), "alice"))));
    }

    @Test
    void anExitWithoutReasonIsRefused() {
        assertEquals("reasonRequired", code(assertThrows(StatusTransitionException.class,
                () -> service.transitionEnrollment(TENANT, 10L, request("CANCELLED"), "alice"))));
    }

    @Test
    void startingWithoutAnAssignedClassIsBlocked() {
        List<StatusTransitionOptionDto> options = service.enrollmentTransitions(TENANT, 10L);

        StatusTransitionOptionDto active = options.stream().filter(o -> o.getStatus().equals("ACTIVE")).findFirst().orElseThrow();
        assertEquals(List.of("assignment.missing"), active.getBlockers());
        assertEquals("blocked", code(assertThrows(StatusTransitionException.class,
                () -> service.transitionEnrollment(TENANT, 10L, request("ACTIVE"), "alice"))));
    }

    @Test
    void aClosedSchoolYearBlocksTheAdmissionSteps() {
        SchoolYear closed = new SchoolYear();
        closed.setStatus(IEnumSchoolYearStatus.Type.CLOSED);
        when(years.findByTenantAndCode(TENANT, "SY2026")).thenReturn(Optional.of(closed));

        List<String> blockers = service.enrollmentBlockers(TENANT, enrollment, IEnumEnrollmentStatus.Types.ACTIVE);

        assertTrue(blockers.contains("year.notOpen"));
    }

    @Test
    void aCompetingRegistrationOfTheSameStudentAndYearBlocksTheSeat() {
        studentEnrollments.add(enrollment(11L, "REG-2", IEnumEnrollmentStatus.Types.ACTIVE));

        List<String> blockers = service.enrollmentBlockers(TENANT, enrollment, IEnumEnrollmentStatus.Types.CONFIRMED);

        assertTrue(blockers.contains("enrollment.conflict"));
    }

    @Test
    void startingAnEnrollmentRecordsItAndMakesTheStudentEnrolled() {
        Assignment live = Assignment.builder().id(5L).enrollment(10L).status(IEnumAssignmentStatus.Types.PROVISIONAL).build();
        when(assignments.findOfEnrollmentWithStatus(eq(TENANT), eq(10L), anyCollection())).thenReturn(List.of(live));

        service.transitionEnrollment(TENANT, 10L, request("ACTIVE"), "alice");

        assertEquals(IEnumEnrollmentStatus.Types.ACTIVE, enrollment.getStatus());
        assertEquals(IEnumStudentStatus.Types.ENROLLED, student.getStatus());
        List<StatusChange> changes = recorded(2);
        assertEquals(StatusChange.ENROLLMENT, changes.get(0).getSubjectType());
        assertEquals("CONFIRMED", changes.get(0).getFromStatus());
        assertEquals("ACTIVE", changes.get(0).getToStatus());
        assertEquals("alice", changes.get(0).getChangedBy());
        assertEquals(TODAY, changes.get(0).getEffectiveDate());
        assertEquals(StatusChange.STUDENT, changes.get(1).getSubjectType());
        assertEquals(StatusWorkflowService.SYSTEM_ACTOR, changes.get(1).getChangedBy());
    }

    @Test
    void aSuspensionDecidedBySchoolIsNotOverriddenByAnEnrollmentEvent() {
        student.setStatus(IEnumStudentStatus.Types.SUSPENDED);
        Assignment live = Assignment.builder().id(5L).enrollment(10L).status(IEnumAssignmentStatus.Types.DEFINITIVE).build();
        when(assignments.findOfEnrollmentWithStatus(eq(TENANT), eq(10L), anyCollection())).thenReturn(List.of(live));

        service.transitionEnrollment(TENANT, 10L, request("ACTIVE"), "alice");

        assertEquals(IEnumStudentStatus.Types.SUSPENDED, student.getStatus());
        recorded(1);
    }

    @Test
    void withdrawingAnAttendingEnrollmentEndsItsAssignmentsAndTheStudentLeaves() {
        enrollment.setStatus(IEnumEnrollmentStatus.Types.ACTIVE);
        student.setStatus(IEnumStudentStatus.Types.ENROLLED);
        Assignment live = Assignment.builder().id(5L).enrollment(10L).status(IEnumAssignmentStatus.Types.DEFINITIVE).build();
        when(assignments.findOfEnrollmentWithStatus(eq(TENANT), eq(10L), anyCollection())).thenReturn(List.of(live));

        service.transitionEnrollment(TENANT, 10L, request("WITHDRAWN", IEnumStatusChangeReason.Types.FAMILY_REQUEST), "alice");

        assertEquals(IEnumEnrollmentStatus.Types.WITHDRAWN, enrollment.getStatus());
        assertEquals(IEnumAssignmentStatus.Types.ENDED, live.getStatus());
        assertEquals(TODAY, live.getEndDate());
        assertEquals(IEnumStudentStatus.Types.WITHDRAWN, student.getStatus());
        assertEquals(IEnumStatusChangeReason.Types.FAMILY_REQUEST, recorded(2).get(0).getReason());
    }

    @Test
    void theStudentStaysEnrolledWhenAnotherEnrollmentIsStillAttending() {
        enrollment.setStatus(IEnumEnrollmentStatus.Types.ACTIVE);
        student.setStatus(IEnumStudentStatus.Types.ENROLLED);
        Enrollment other = enrollment(11L, "REG-2", IEnumEnrollmentStatus.Types.EXCHANGE);
        other.setSchoolYear("SY2025");
        studentEnrollments.add(other);

        service.transitionEnrollment(TENANT, 10L, request("TRANSFERRED", IEnumStatusChangeReason.Types.RELOCATION), "alice");

        assertEquals(IEnumStudentStatus.Types.ENROLLED, student.getStatus());
        recorded(1);
    }

    @Test
    void expellingAStudentClosesEveryOpenEnrollment() {
        student.setStatus(IEnumStudentStatus.Types.ENROLLED);
        enrollment.setStatus(IEnumEnrollmentStatus.Types.ACTIVE);
        Enrollment next = enrollment(11L, "REG-2", IEnumEnrollmentStatus.Types.PRE_ENROLLED);
        next.setSchoolYear("SY2027");
        studentEnrollments.add(next);

        service.transitionStudent(TENANT, 1L, request("EXPELLED", IEnumStatusChangeReason.Types.DISCIPLINARY), "alice");

        assertEquals(IEnumStudentStatus.Types.EXPELLED, student.getStatus());
        assertEquals(IEnumEnrollmentStatus.Types.EXPELLED, enrollment.getStatus());
        assertEquals(IEnumEnrollmentStatus.Types.CANCELLED, next.getStatus());
        recorded(3);
    }

    @Test
    void aStudentCannotBecomeEnrolledWithoutAnAttendingEnrollment() {
        assertEquals("blocked", code(assertThrows(StatusTransitionException.class,
                () -> service.transitionStudent(TENANT, 1L, request("ENROLLED"), "alice"))));
    }

    @Test
    void aLeavingStatusAskedWithoutReasonIsRefused() {
        student.setStatus(IEnumStudentStatus.Types.ENROLLED);

        assertEquals("reasonRequired", code(assertThrows(StatusTransitionException.class,
                () -> service.transitionStudent(TENANT, 1L, request("WITHDRAWN"), "alice"))));
    }

    @Test
    void nothingIsRecordedWhenTheChangeIsRefused() {
        assertThrows(StatusTransitionException.class,
                () -> service.transitionEnrollment(TENANT, 10L, request("COMPLETED"), "alice"));

        verify(history, times(0)).save(any());
    }
}
