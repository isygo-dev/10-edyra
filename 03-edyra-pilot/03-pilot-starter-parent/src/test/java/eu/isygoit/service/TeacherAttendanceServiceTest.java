package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherAttendanceEntryDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionDecisionDto;
import eu.isygoit.dto.data.RepeatedAttendanceAlertDto;
import eu.isygoit.dto.data.TeacherAttendanceFollowUpCreateDto;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherStudentAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherAttendanceSaveRequestDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.model.StudentAttendanceChangeHistory;
import eu.isygoit.model.StudentAttendanceCorrectionRequest;
import eu.isygoit.repository.SettingsRepository;
import eu.isygoit.repository.StudentAttendanceChangeHistoryRepository;
import eu.isygoit.repository.StudentAttendanceCorrectionRequestRepository;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TeacherAttendanceStudentView;
import eu.isygoit.service.impl.StudentAttendanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TeacherAttendanceServiceTest {

    private static final String TENANT = "school";
    private static final String USER = "teacher-account";
    private static final Long SLOT_ID = 17L;
    private static final LocalDate DATE = LocalDate.now().minusDays(1);

    private TeacherScheduleService teacherScheduleService;
    private StudentRepository studentRepository;
    private StudentAttendanceRepository attendanceRepository;
    private StudentAttendanceChangeHistoryRepository historyRepository;
    private StudentAttendanceCorrectionRequestRepository correctionRequestRepository;
    private SettingsRepository settingsRepository;
    private StudentAttendanceService attendanceWriteService;
    private TimeTableSlotRepository slotRepository;
    private StudentWellbeingFollowUpService followUpService;
    private TeacherAttendanceService service;

    @BeforeEach
    void setUp() {
        teacherScheduleService = mock(TeacherScheduleService.class);
        studentRepository = mock(StudentRepository.class);
        attendanceRepository = mock(StudentAttendanceRepository.class);
        historyRepository = mock(StudentAttendanceChangeHistoryRepository.class);
        correctionRequestRepository = mock(StudentAttendanceCorrectionRequestRepository.class);
        settingsRepository = mock(SettingsRepository.class);
        attendanceWriteService = mock(StudentAttendanceService.class);
        slotRepository = mock(TimeTableSlotRepository.class);
        followUpService = mock(StudentWellbeingFollowUpService.class);
        service = new TeacherAttendanceService(teacherScheduleService, studentRepository,
                attendanceRepository, historyRepository, correctionRequestRepository, settingsRepository,
                attendanceWriteService, slotRepository, followUpService);

        when(settingsRepository.findByTenantIgnoreCase(TENANT)).thenReturn(List.of());
        when(teacherScheduleService.getDay(TENANT, USER, DATE))
                .thenReturn(Optional.of(TeacherDayDto.builder().date(DATE).lessons(List.of(lesson())).build()));
        List<TeacherAttendanceStudentView> roster = List.of(
                rosterStudent(1L, "STU-1", "Ari", "Smith", true),
                rosterStudent(2L, "STU-2", "Mina", "Jones", false));
        when(studentRepository.findAttendanceRoster(TENANT, "CLS-3B", IEnumStudentStatus.Types.ENROLLED))
                .thenReturn(roster);
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE)).thenReturn(List.of());
        when(historyRepository
                .findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateOrderByChangedAtDesc(
                        TENANT, "CLS-3B", SLOT_ID, DATE)).thenReturn(List.of());
        when(correctionRequestRepository
                .findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateAndStudentCodeIgnoreCaseAndRequestState(
                        TENANT, "CLS-3B", SLOT_ID, DATE, "STU-1", "PENDING"))
                .thenReturn(Optional.empty());
        when(attendanceWriteService.create(eq(TENANT), any(StudentAttendance.class)))
                .thenAnswer(invocation -> invocation.getArgument(1));
    }

    @Test
    void getReturnsPilotRosterWithUnmarkedStudentsAndExistingStatuses() {
        StudentAttendance saved = StudentAttendance.builder()
                .studentCode("STU-1")
                .status(IEnumAttendanceStatus.Types.PRESENT)
                .recordedBy(USER)
                .createDate(DATE.atTime(8, 7))
                .build();
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenReturn(List.of(saved));

        var result = service.get(TENANT, USER, SLOT_ID, DATE);

        assertEquals(2, result.getStudents().size());
        assertEquals(1L, result.getStudents().get(0).getStudentId());
        assertTrue(result.getStudents().get(0).isSupportFlag());
        assertNull(result.getStudents().get(1).getStatus());
        assertEquals(IEnumAttendanceStatus.Types.PRESENT, result.getStudents().get(0).getStatus());
        assertNull(result.getStudents().get(0).getArrivalTime());
        assertEquals(1, result.getMarkedCount());
        assertEquals(USER, result.getRecordedBy());
        assertEquals(DATE.atTime(8, 7), result.getSavedAt());
        assertTrue(result.isSavedByCurrentUser());
    }

    @Test
    void trendsKeepAbsenceLateAndExcusedCountsSeparate() {
        LocalDate from = DATE.minusDays(30);
        when(teacherScheduleService.teachesClass(TENANT, USER, "CLS-3B")).thenReturn(true);
        when(attendanceRepository.findForFollowUpSearch(
                eq(TENANT), eq(from), eq(DATE), eq("CLS-3B"), org.mockito.ArgumentMatchers.isNull()))
                .thenReturn(List.of(
                        attendance("STU-1", IEnumAttendanceStatus.Types.ABSENT),
                        attendance("STU-1", IEnumAttendanceStatus.Types.LATE),
                        attendance("STU-1", IEnumAttendanceStatus.Types.EXCUSED)));
        when(followUpService.searchRepetitionsForTenant(TENANT, from, DATE, "CLS-3B", null))
                .thenReturn(List.of());

        TeacherAttendanceTrendDto trends = service.trends(TENANT, USER, "CLS-3B", from, DATE);
        TeacherStudentAttendanceTrendDto student = trends.getStudents().stream()
                .filter(row -> "STU-1".equals(row.getStudentCode())).findFirst().orElseThrow();

        assertEquals(1, student.getAbsenceCount());
        assertEquals(1, student.getLateCount());
        assertEquals(1, student.getExcusedCount());
        assertEquals(from, trends.getPeriodStart());
        assertEquals(DATE, trends.getPeriodEnd());
    }

    @Test
    void trendsAreUnavailableForAClassOutsideTheTeachersPublishedTimetable() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.trends(TENANT, USER, "CLS-OTHER", DATE.minusDays(30), DATE));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(attendanceRepository, slotRepository, followUpService);
    }

    @Test
    void studentTrendsOnlyLoadAttendanceFromTheTeachersOwnLessonSlots() {
        LocalDate from = DATE.minusDays(30);
        when(teacherScheduleService.getMyClassSlotIds(TENANT, USER, "CLS-3B"))
                .thenReturn(List.of(SLOT_ID));
        when(attendanceRepository.findTeacherStudentHistory(
                TENANT, "CLS-3B", "STU-1", from, DATE, List.of(SLOT_ID)))
                .thenReturn(List.of(StudentAttendance.builder()
                        .studentCode("STU-1")
                        .slotId(SLOT_ID)
                        .status(IEnumAttendanceStatus.Types.PRESENT)
                        .build(),
                        StudentAttendance.builder()
                        .studentCode("STU-1")
                        .slotId(SLOT_ID)
                        .status(IEnumAttendanceStatus.Types.ABSENT)
                        .build()));

        TeacherAttendanceTrendDto trends = service.studentTrends(
                TENANT, USER, "CLS-3B", "STU-1", from, DATE);

        assertEquals(1, trends.getStudents().size());
        assertEquals("STU-1", trends.getStudents().get(0).getStudentCode());
        assertEquals(1, trends.getStudents().get(0).getPresentCount());
        assertEquals(1, trends.getStudents().get(0).getAbsenceCount());
        assertEquals("PILOT_TEACHER_ATTENDANCE", trends.getSource());
        verify(attendanceRepository).findTeacherStudentHistory(
                TENANT, "CLS-3B", "STU-1", from, DATE, List.of(SLOT_ID));
    }

    @Test
    void studentTrendsDoNotQueryAttendanceForAClassOutsideTheTeachersScope() {
        when(teacherScheduleService.getMyClassSlotIds(TENANT, USER, "CLS-OTHER"))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.studentTrends(
                        TENANT, USER, "CLS-OTHER", "STU-1", DATE.minusDays(30), DATE));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(attendanceRepository, slotRepository);
    }

    @Test
    void studentTrendsDoNotQueryAttendanceForAStudentOutsideTheClassRoster() {
        when(teacherScheduleService.getMyClassSlotIds(TENANT, USER, "CLS-3B"))
                .thenReturn(List.of(SLOT_ID));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.studentTrends(
                        TENANT, USER, "CLS-3B", "STU-OUTSIDE", DATE.minusDays(30), DATE));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(attendanceRepository, slotRepository);
    }

    @Test
    void attendanceReferralRechecksTheApprovedRepeatedThreshold() {
        LocalDate from = DATE.minusDays(10);
        RepeatedAttendanceAlertDto alert = RepeatedAttendanceAlertDto.builder()
                .studentCode("STU-1")
                .classCode("CLS-3B")
                .attendanceStatus(IEnumAttendanceStatus.Types.ABSENT)
                .periodStart(from)
                .periodEnd(DATE)
                .occurrenceCount(3)
                .repeated(true)
                .build();
        when(teacherScheduleService.teachesClass(TENANT, USER, "CLS-3B")).thenReturn(true);
        when(followUpService.searchRepetitionsForTenant(
                TENANT, from, DATE, "CLS-3B", IEnumAttendanceStatus.Types.ABSENT))
                .thenReturn(List.of(alert));
        TeacherAttendanceFollowUpCreateDto request = TeacherAttendanceFollowUpCreateDto.builder()
                .studentCode("STU-1")
                .attendanceStatus(IEnumAttendanceStatus.Types.ABSENT)
                .periodStart(from)
                .periodEnd(DATE)
                .responsible("School life")
                .dueDate(DATE.plusDays(7))
                .build();

        service.createAttendanceFollowUp(TENANT, USER, "CLS-3B", request);

        verify(followUpService).createCase(eq(TENANT), any());
    }

    @Test
    void saveCreatesOnlyMarkedRowsScopedToThePublishedLesson() {
        List<StudentAttendance> records = new ArrayList<>();
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenAnswer(invocation -> List.copyOf(records));
        when(attendanceWriteService.create(eq(TENANT), any(StudentAttendance.class)))
                .thenAnswer(invocation -> {
                    StudentAttendance record = invocation.getArgument(1);
                    records.add(record);
                    return record;
                });

        var result = service.save(TENANT, USER, SLOT_ID, TeacherAttendanceSaveRequestDto.builder()
                .date(DATE)
                .entries(List.of(
                        entry("STU-1", IEnumAttendanceStatus.Types.PRESENT),
                        entry("STU-2", null)))
                .build());

        assertEquals(1, records.size());
        assertEquals(SLOT_ID, records.get(0).getSlotId());
        assertEquals("CLS-3B", records.get(0).getClassCode());
        assertEquals(DATE, records.get(0).getAttendanceDate());
        assertEquals("STU-1", records.get(0).getStudentCode());
        assertEquals(USER, records.get(0).getRecordedBy());
        assertEquals(1, result.getMarkedCount());
        verify(attendanceWriteService).create(eq(TENANT), any(StudentAttendance.class));
    }

    @Test
    void saveRejectsUnknownOrIncompleteRosterInsteadOfWritingOutsideTheClass() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.save(TENANT, USER, SLOT_ID, TeacherAttendanceSaveRequestDto.builder()
                        .date(DATE)
                        .entries(List.of(entry("STU-1", IEnumAttendanceStatus.Types.ABSENT)))
                        .build()));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void savePersistsArrivalTimeForLateStudent() {
        List<StudentAttendance> records = new ArrayList<>();
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenAnswer(invocation -> List.copyOf(records));
        when(attendanceWriteService.create(eq(TENANT), any(StudentAttendance.class)))
                .thenAnswer(invocation -> {
                    StudentAttendance record = invocation.getArgument(1);
                    records.add(record);
                    return record;
                });

        var result = service.save(TENANT, USER, SLOT_ID, TeacherAttendanceSaveRequestDto.builder()
                .date(DATE)
                .entries(List.of(
                        entry("STU-1", IEnumAttendanceStatus.Types.LATE, LocalTime.of(8, 15)),
                        entry("STU-2", null)))
                .build());

        assertEquals(LocalTime.of(8, 15), records.get(0).getArrivalTime());
        assertEquals(LocalTime.of(8, 15), result.getStudents().get(0).getArrivalTime());
    }

    @Test
    void saveRejectsLateArrivalOutsideLessonHours() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.save(TENANT, USER, SLOT_ID, TeacherAttendanceSaveRequestDto.builder()
                        .date(DATE)
                        .entries(List.of(
                                entry("STU-1", IEnumAttendanceStatus.Types.LATE, LocalTime.of(9, 1)),
                                entry("STU-2", null)))
                        .build()));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void saveAuditsInWindowCorrectionsAndReturnsHistory() {
        StudentAttendance saved = StudentAttendance.builder()
                .studentCode("STU-1")
                .classCode("CLS-3B")
                .status(IEnumAttendanceStatus.Types.PRESENT)
                .recordedBy(USER)
                .build();
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenReturn(List.of(saved));
        StudentAttendanceChangeHistory history = StudentAttendanceChangeHistory.builder()
                .studentCode("STU-1")
                .classCode("CLS-3B")
                .slotId(SLOT_ID)
                .attendanceDate(DATE)
                .fromStatus(IEnumAttendanceStatus.Types.PRESENT)
                .toStatus(IEnumAttendanceStatus.Types.ABSENT)
                .changedBy(USER)
                .changedAt(LocalDateTime.of(2026, 12, 4, 10, 0))
                .reason("Marked the wrong student")
                .build();
        when(historyRepository
                .findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateOrderByChangedAtDesc(
                        TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenReturn(List.of(history));

        var result = service.save(TENANT, USER, SLOT_ID, TeacherAttendanceSaveRequestDto.builder()
                .date(DATE)
                .entries(List.of(
                        TeacherAttendanceEntryDto.builder()
                                .studentCode("STU-1")
                                .status(IEnumAttendanceStatus.Types.ABSENT)
                                .reason("Marked the wrong student")
                                .build(),
                        entry("STU-2", null)))
                .build());

        assertEquals(IEnumAttendanceStatus.Types.ABSENT, saved.getStatus());
        assertEquals(1, result.getStudents().get(0).getHistory().size());
        assertEquals("Marked the wrong student", result.getStudents().get(0).getHistory().get(0).getReason());
        ArgumentCaptor<StudentAttendanceChangeHistory> historyCaptor =
                ArgumentCaptor.forClass(StudentAttendanceChangeHistory.class);
        verify(historyRepository).save(historyCaptor.capture());
        assertEquals(IEnumAttendanceStatus.Types.PRESENT, historyCaptor.getValue().getFromStatus());
        assertEquals(IEnumAttendanceStatus.Types.ABSENT, historyCaptor.getValue().getToStatus());
        assertEquals(USER, historyCaptor.getValue().getChangedBy());
        assertEquals("Marked the wrong student", historyCaptor.getValue().getReason());
    }

    @Test
    void saveRoutesOutOfWindowCorrectionToSchoolLifeWithoutChangingAttendance() {
        LocalDate oldDate = LocalDate.now().minusDays(8);
        when(teacherScheduleService.getDay(TENANT, USER, oldDate))
                .thenReturn(Optional.of(TeacherDayDto.builder().date(oldDate)
                        .lessons(List.of(lesson())).build()));
        StudentAttendance saved = StudentAttendance.builder()
                .studentCode("STU-1")
                .classCode("CLS-3B")
                .status(IEnumAttendanceStatus.Types.PRESENT)
                .build();
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, oldDate))
                .thenReturn(List.of(saved));
        when(correctionRequestRepository
                .findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateAndStudentCodeIgnoreCaseAndRequestState(
                        TENANT, "CLS-3B", SLOT_ID, oldDate, "STU-1", "PENDING"))
                .thenReturn(Optional.empty());
        when(correctionRequestRepository.save(any(StudentAttendanceCorrectionRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(historyRepository
                .findByTenantIgnoreCaseAndClassCodeIgnoreCaseAndSlotIdAndAttendanceDateOrderByChangedAtDesc(
                        TENANT, "CLS-3B", SLOT_ID, oldDate))
                .thenReturn(List.of());

        var result = service.save(TENANT, USER, SLOT_ID, TeacherAttendanceSaveRequestDto.builder()
                .date(oldDate)
                .entries(List.of(
                        TeacherAttendanceEntryDto.builder()
                                .studentCode("STU-1")
                                .status(IEnumAttendanceStatus.Types.ABSENT)
                                .reason("Correction after the window")
                                .build(),
                        entry("STU-2", null)))
                .build());

        assertEquals(IEnumAttendanceStatus.Types.PRESENT, saved.getStatus());
        assertEquals(1, result.getCorrectionRequestsSubmitted().size());
        assertEquals(IEnumAttendanceStatus.Types.ABSENT,
                result.getCorrectionRequestsSubmitted().get(0).getToStatus());
    }

    @Test
    void approvingPendingCorrectionAppliesItAndCreatesHistory() {
        StudentAttendanceCorrectionRequest request = pendingCorrection();
        StudentAttendance current = StudentAttendance.builder()
                .studentCode("STU-1")
                .classCode("CLS-3B")
                .slotId(SLOT_ID)
                .attendanceDate(DATE)
                .status(IEnumAttendanceStatus.Types.PRESENT)
                .build();
        when(correctionRequestRepository.findByTenantIgnoreCaseAndId(TENANT, 42L))
                .thenReturn(Optional.of(request));
        when(correctionRequestRepository.save(any(StudentAttendanceCorrectionRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenReturn(List.of(current));

        var result = service.reviewCorrection(TENANT, "school-life-user", 42L,
                TeacherAttendanceCorrectionDecisionDto.builder()
                        .approved(true)
                        .reviewReason("Verified against the register")
                        .build());

        assertEquals("APPROVED", result.getRequestState());
        assertEquals("school-life-user", result.getReviewedBy());
        assertEquals("Verified against the register", result.getReviewReason());
        assertEquals(IEnumAttendanceStatus.Types.ABSENT, current.getStatus());
        verify(attendanceRepository).save(current);
        ArgumentCaptor<StudentAttendanceChangeHistory> historyCaptor =
                ArgumentCaptor.forClass(StudentAttendanceChangeHistory.class);
        verify(historyRepository).save(historyCaptor.capture());
        assertEquals("school-life-user", historyCaptor.getValue().getChangedBy());
        assertEquals(IEnumAttendanceStatus.Types.PRESENT, historyCaptor.getValue().getFromStatus());
        assertEquals(IEnumAttendanceStatus.Types.ABSENT, historyCaptor.getValue().getToStatus());
    }

    @Test
    void rejectingPendingCorrectionDoesNotChangeAttendance() {
        StudentAttendanceCorrectionRequest request = pendingCorrection();
        when(correctionRequestRepository.findByTenantIgnoreCaseAndId(TENANT, 42L))
                .thenReturn(Optional.of(request));
        when(correctionRequestRepository.save(any(StudentAttendanceCorrectionRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.reviewCorrection(TENANT, "school-life-user", 42L,
                TeacherAttendanceCorrectionDecisionDto.builder()
                        .approved(false)
                        .reviewReason("The original source confirms presence")
                        .build());

        assertEquals("REJECTED", result.getRequestState());
        assertEquals("school-life-user", result.getReviewedBy());
        verify(attendanceRepository, org.mockito.Mockito.never()).save(any(StudentAttendance.class));
        verify(historyRepository, org.mockito.Mockito.never()).save(any(StudentAttendanceChangeHistory.class));
    }

    @Test
    void approvingStaleCorrectionReturnsConflictWithoutApplyingIt() {
        StudentAttendanceCorrectionRequest request = pendingCorrection();
        StudentAttendance current = StudentAttendance.builder()
                .studentCode("STU-1")
                .status(IEnumAttendanceStatus.Types.ABSENT)
                .build();
        when(correctionRequestRepository.findByTenantIgnoreCaseAndId(TENANT, 42L))
                .thenReturn(Optional.of(request));
        when(attendanceRepository.findForLesson(TENANT, "CLS-3B", SLOT_ID, DATE))
                .thenReturn(List.of(current));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reviewCorrection(TENANT, "school-life-user", 42L,
                        TeacherAttendanceCorrectionDecisionDto.builder().approved(true).build()));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(correctionRequestRepository, org.mockito.Mockito.never())
                .save(any(StudentAttendanceCorrectionRequest.class));
        verify(historyRepository, org.mockito.Mockito.never()).save(any(StudentAttendanceChangeHistory.class));
    }

    @Test
    void teacherCannotLoadAttendanceForAnUnassignedLesson() {
        when(teacherScheduleService.getDay(TENANT, USER, DATE))
                .thenReturn(Optional.of(TeacherDayDto.builder().date(DATE).lessons(List.of()).build()));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.get(TENANT, USER, SLOT_ID, DATE));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private static TeacherLessonDto lesson() {
        return TeacherLessonDto.builder()
                .slotId(SLOT_ID)
                .classCode("CLS-3B")
                .className("Class 3B")
                .subjectName("Mathematics")
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(9, 0))
                .build();
    }

    private static StudentAttendanceCorrectionRequest pendingCorrection() {
        return StudentAttendanceCorrectionRequest.builder()
                .id(42L)
                .tenant(TENANT)
                .studentCode("STU-1")
                .classCode("CLS-3B")
                .slotId(SLOT_ID)
                .attendanceDate(DATE)
                .fromStatus(IEnumAttendanceStatus.Types.PRESENT)
                .toStatus(IEnumAttendanceStatus.Types.ABSENT)
                .requestState("PENDING")
                .requestedBy(USER)
                .requestedAt(LocalDateTime.now())
                .reason("Attendance entry correction")
                .build();
    }

    private static TeacherAttendanceEntryDto entry(String studentCode, IEnumAttendanceStatus.Types status) {
        return entry(studentCode, status, null);
    }

    private static TeacherAttendanceEntryDto entry(String studentCode, IEnumAttendanceStatus.Types status,
                                                   LocalTime arrivalTime) {
        return TeacherAttendanceEntryDto.builder()
                .studentCode(studentCode)
                .status(status)
                .arrivalTime(arrivalTime)
                .build();
    }

    private static TeacherAttendanceStudentView rosterStudent(
            Long id, String code, String firstName, String lastName, boolean supportFlag) {
        TeacherAttendanceStudentView student = mock(TeacherAttendanceStudentView.class);
        when(student.getStudentId()).thenReturn(id);
        when(student.getStudentCode()).thenReturn(code);
        when(student.getFirstName()).thenReturn(firstName);
        when(student.getLastName()).thenReturn(lastName);
        when(student.getSupportFlag()).thenReturn(supportFlag);
        return student;
    }

    private static StudentAttendance attendance(String studentCode, IEnumAttendanceStatus.Types status) {
        return StudentAttendance.builder()
                .studentCode(studentCode)
                .classCode("CLS-3B")
                .attendanceDate(DATE)
                .status(status)
                .build();
    }
}
