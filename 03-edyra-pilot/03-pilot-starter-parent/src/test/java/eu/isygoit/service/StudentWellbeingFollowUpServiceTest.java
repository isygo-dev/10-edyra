package eu.isygoit.service;

import eu.isygoit.dto.common.RequestContextDto;
import eu.isygoit.dto.data.AttendanceFollowUpPolicyDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumFollowUpPolicyState;
import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.model.AttendanceFollowUpPolicy;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.model.WellbeingFollowUp;
import eu.isygoit.repository.AttendanceFollowUpPolicyRepository;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.repository.WellbeingFollowUpActionRepository;
import eu.isygoit.repository.WellbeingFollowUpRepository;
import eu.isygoit.dto.data.WellbeingFollowUpActionCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpResolveDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentWellbeingFollowUpServiceTest {

    @Mock
    private StudentAttendanceRepository attendanceRepository;
    @Mock
    private AttendanceFollowUpPolicyRepository policyRepository;
    @Mock
    private WellbeingFollowUpRepository followUpRepository;
    @Mock
    private WellbeingFollowUpActionRepository actionRepository;
    @Mock
    private RequestContextService requestContextService;

    private StudentWellbeingFollowUpService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new StudentWellbeingFollowUpService(attendanceRepository, policyRepository,
                followUpRepository, actionRepository, requestContextService);
        when(requestContextService.getCurrentContext()).thenReturn(
                RequestContextDto.builder().senderTenant("school").senderUser("director").build());
    }

    @Test
    void reportsMaximumOccurrenceCountInsideApprovedRollingWindow() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 20);
        AttendanceFollowUpPolicy policy = approvedPolicy(5, 2, 3);
        when(policyRepository.findByTenantAndStateOrderByRevisionDesc(
                "school", IEnumFollowUpPolicyState.Types.APPROVED)).thenReturn(List.of(policy));
        when(attendanceRepository.findForFollowUpSearch("school", from, to, null, null))
                .thenReturn(List.of(
                        attendance("STU-1", IEnumAttendanceStatus.Types.ABSENT, from),
                        attendance("STU-1", IEnumAttendanceStatus.Types.ABSENT, from.plusDays(2)),
                        attendance("STU-1", IEnumAttendanceStatus.Types.ABSENT, from.plusDays(12)),
                        attendance("STU-1", IEnumAttendanceStatus.Types.PRESENT, from.plusDays(13))));

        var result = service.searchRepetitions(from, to, null, null);

        assertEquals(1, result.size());
        assertEquals(2, result.get(0).getOccurrenceCount());
        assertEquals(from, result.get(0).getPeriodStart());
        assertEquals(from.plusDays(2), result.get(0).getPeriodEnd());
        assertTrue(result.get(0).isRepeated());
        assertFalse(result.get(0).isEscalated());
        assertEquals(IEnumAttendanceStatus.Types.ABSENT, result.get(0).getAttendanceStatus());
        verify(attendanceRepository).findForFollowUpSearch("school", from, to, null, null);
    }

    @Test
    void doesNotGenerateAlertsWithoutApprovedSchoolPolicy() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = from.plusDays(10);
        when(policyRepository.findByTenantAndStateOrderByRevisionDesc(
                "school", IEnumFollowUpPolicyState.Types.APPROVED)).thenReturn(List.of());

        assertTrue(service.searchRepetitions(from, to, "CLASS-A", IEnumAttendanceStatus.Types.ABSENT).isEmpty());
    }

    @Test
    void requiresPolicySubmissionAndApprovalBeforeRulesBecomeActive() {
        when(policyRepository.findByTenantAndStateOrderByRevisionDesc(
                "school", IEnumFollowUpPolicyState.Types.PENDING_APPROVAL)).thenReturn(List.of());
        when(policyRepository.findMaxRevisionByTenant("school")).thenReturn(null);
        when(policyRepository.save(any())).thenAnswer(invocation -> {
            AttendanceFollowUpPolicy policy = invocation.getArgument(0);
            policy.setId(42L);
            return policy;
        });
        AttendanceFollowUpPolicy policy = new AttendanceFollowUpPolicy();
        when(policyRepository.findByTenantAndId("school", 42L)).thenReturn(Optional.of(policy));
        AttendanceFollowUpPolicyDto request = AttendanceFollowUpPolicyDto.builder()
                .windowDays(30)
                .absenceThreshold(3)
                .lateThreshold(4)
                .absenceEscalationThreshold(5)
                .lateEscalationThreshold(6)
                .build();

        var draft = service.createPolicy(request);
        var submitted = service.submitPolicy(draft.getId());
        var approved = service.approvePolicy(draft.getId());

        assertEquals(IEnumFollowUpPolicyState.Types.DRAFT, draft.getState());
        assertEquals(IEnumFollowUpPolicyState.Types.PENDING_APPROVAL, submitted.getState());
        assertEquals("director", submitted.getSubmittedBy());
        assertEquals(IEnumFollowUpPolicyState.Types.APPROVED, approved.getState());
        assertEquals("director", approved.getApprovedBy());
    }

    @Test
    void escalatesLateAttendanceAtTheApprovedEscalationThreshold() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = from.plusDays(10);
        AttendanceFollowUpPolicy policy = approvedPolicy(10, 3, 5);
        policy.setLateThreshold(2);
        policy.setLateEscalationThreshold(3);
        when(policyRepository.findByTenantAndStateOrderByRevisionDesc(
                "school", IEnumFollowUpPolicyState.Types.APPROVED)).thenReturn(List.of(policy));
        when(attendanceRepository.findForFollowUpSearch("school", from, to, null, IEnumAttendanceStatus.Types.LATE))
                .thenReturn(List.of(
                        attendance("STU-1", IEnumAttendanceStatus.Types.LATE, from),
                        attendance("STU-1", IEnumAttendanceStatus.Types.LATE, from.plusDays(1)),
                        attendance("STU-1", IEnumAttendanceStatus.Types.LATE, from.plusDays(2))));

        var result = service.searchRepetitions(from, to, null, IEnumAttendanceStatus.Types.LATE);

        assertEquals(1, result.size());
        assertTrue(result.get(0).isRepeated());
        assertTrue(result.get(0).isEscalated());
    }

    @Test
    void excludesPresentRecordsAndKeepsExcusedRecordsNonTriggering() {
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = from.plusDays(10);
        AttendanceFollowUpPolicy policy = approvedPolicy(10, 2, 3);
        when(policyRepository.findByTenantAndStateOrderByRevisionDesc(
                "school", IEnumFollowUpPolicyState.Types.APPROVED)).thenReturn(List.of(policy));
        when(attendanceRepository.findForFollowUpSearch(
                "school", from, to, "CLASS-A", IEnumAttendanceStatus.Types.EXCUSED))
                .thenReturn(List.of(
                        attendance("STU-1", IEnumAttendanceStatus.Types.PRESENT, from),
                        attendance("STU-1", IEnumAttendanceStatus.Types.EXCUSED, from),
                        attendance("STU-1", IEnumAttendanceStatus.Types.EXCUSED, from.plusDays(1)),
                        attendance("STU-1", IEnumAttendanceStatus.Types.EXCUSED, from.plusDays(2))));

        var result = service.searchRepetitions(from, to, "CLASS-A", IEnumAttendanceStatus.Types.EXCUSED);

        assertEquals(1, result.size());
        assertEquals(IEnumAttendanceStatus.Types.EXCUSED, result.get(0).getAttendanceStatus());
        assertEquals(3, result.get(0).getOccurrenceCount());
        assertFalse(result.get(0).isRepeated());
        assertFalse(result.get(0).isEscalated());
    }

    @Test
    void recordsActionsAndResolutionOnTheTenantScopedFollowUp() {
        WellbeingFollowUp followUp = WellbeingFollowUp.builder()
                .id(17L)
                .tenant("school")
                .studentCode("STU-1")
                .classCode("CLASS-A")
                .status(IEnumWellbeingFollowUpStatus.Types.OPEN)
                .build();
        when(followUpRepository.findByTenantAndId("school", 17L)).thenReturn(Optional.of(followUp));
        when(actionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(followUpRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(actionRepository.findByTenantAndFollowUpId("school", 17L)).thenReturn(List.of());

        var action = service.addAction(17L,
                WellbeingFollowUpActionCreateDto.builder().actionText("Contacted the family").build());
        assertEquals(IEnumWellbeingFollowUpStatus.Types.IN_PROGRESS, followUp.getStatus());
        var resolved = service.resolveCase(17L,
                WellbeingFollowUpResolveDto.builder().resolutionNotes("Attendance improved").build());

        assertEquals("director", action.getPerformedBy());
        assertEquals("Contacted the family", action.getActionText());
        assertEquals(IEnumWellbeingFollowUpStatus.Types.RESOLVED, resolved.getStatus());
        assertEquals("Attendance improved", resolved.getResolutionNotes());
        assertTrue(resolved.getResolvedAt() != null);
        verify(followUpRepository, times(2)).findByTenantAndId("school", 17L);
    }

    private AttendanceFollowUpPolicy approvedPolicy(int windowDays, int absenceThreshold,
                                                    int absenceEscalationThreshold) {
        return AttendanceFollowUpPolicy.builder()
                .tenant("school")
                .revision(1)
                .windowDays(windowDays)
                .absenceThreshold(absenceThreshold)
                .lateThreshold(absenceThreshold)
                .absenceEscalationThreshold(absenceEscalationThreshold)
                .lateEscalationThreshold(absenceEscalationThreshold)
                .state(IEnumFollowUpPolicyState.Types.APPROVED)
                .build();
    }

    private StudentAttendance attendance(String studentCode, IEnumAttendanceStatus.Types status,
                                         LocalDate date) {
        StudentAttendance attendance = new StudentAttendance();
        attendance.setStudentCode(studentCode);
        attendance.setClassCode("CLASS-A");
        attendance.setAttendanceDate(date);
        attendance.setStatus(status);
        return attendance;
    }
}
