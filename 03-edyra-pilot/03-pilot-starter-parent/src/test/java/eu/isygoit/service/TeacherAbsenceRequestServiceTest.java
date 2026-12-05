package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherAbsenceRequestCreateDto;
import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.enums.IEnumTeacherAbsenceCategory;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.model.TeacherAbsenceRequest;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.TimetableReplacementRequest;
import eu.isygoit.repository.TeacherAbsenceRequestRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TimetableReplacementRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeacherAbsenceRequestServiceTest {

    private static final String TENANT = "school";
    private static final String USER = "teacher-account";
    private TeacherContextService teacherContextService;
    private TimeTableSlotRepository slotRepository;
    private TeacherAbsenceRequestRepository absenceRepository;
    private TimetableReplacementRequestRepository replacementRepository;
    private TeacherAbsenceRequestService service;

    @BeforeEach
    void setUp() {
        teacherContextService = mock(TeacherContextService.class);
        slotRepository = mock(TimeTableSlotRepository.class);
        absenceRepository = mock(TeacherAbsenceRequestRepository.class);
        replacementRepository = mock(TimetableReplacementRequestRepository.class);
        service = new TeacherAbsenceRequestService(teacherContextService, slotRepository,
                absenceRepository, replacementRepository);

        when(teacherContextService.resolve(TENANT, USER)).thenReturn(TeacherContextDto.builder()
                .status(IEnumTeacherLinkStatus.Types.LINKED)
                .teacherCode("TCH-1")
                .build());
        when(slotRepository.findForTeacher(any(), any(), any(), any())).thenReturn(List.of());
        when(absenceRepository.save(any(TeacherAbsenceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createStoresOnlyAValidPendingRequestAndReturnsItsAffectedLessons() {
        when(absenceRepository.findByTenantAndTeacher(TENANT, "TCH-1")).thenReturn(List.of());
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        TeacherAbsenceRequestCreateDto request = TeacherAbsenceRequestCreateDto.builder()
                .dateFrom(tomorrow)
                .dateUntil(tomorrow.plusDays(2))
                .category(IEnumTeacherAbsenceCategory.Types.TRAINING)
                .note("Workshop")
                .coverWork("Use the assigned exercise.")
                .build();

        var result = service.create(TENANT, USER, request);

        assertEquals(IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL, result.getStatus());
        assertEquals("TCH-1", result.getTeacherCode());
        assertEquals(0, result.getAffectedLessons().size());
        verify(absenceRepository).save(any(TeacherAbsenceRequest.class));
    }

    @Test
    void createRejectsOverlappingPendingOrApprovedRequests() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        when(absenceRepository.findByTenantAndTeacher(TENANT, "TCH-1")).thenReturn(List.of(
                TeacherAbsenceRequest.builder()
                        .dateFrom(tomorrow)
                        .dateUntil(tomorrow.plusDays(1))
                        .status(IEnumTeacherAbsenceStatus.Types.APPROVED)
                        .build()));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(TENANT, USER, TeacherAbsenceRequestCreateDto.builder()
                        .dateFrom(tomorrow.plusDays(1))
                        .dateUntil(tomorrow.plusDays(2))
                        .category(IEnumTeacherAbsenceCategory.Types.PERSONAL)
                        .build()));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void approvalMarksRequestAndCancellationIsLimitedToPendingRequests() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        TeacherAbsenceRequest request = pendingRequest(tomorrow);
        when(absenceRepository.findByTenantAndId(TENANT, request.getId())).thenReturn(Optional.of(request));

        var approved = service.approve(TENANT, request.getId(), "school-life");

        assertEquals(IEnumTeacherAbsenceStatus.Types.APPROVED, approved.getStatus());
        assertEquals("school-life", approved.getReviewedBy());
        assertNotNull(approved.getReviewedAt());

        request.setStatus(IEnumTeacherAbsenceStatus.Types.APPROVED);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.cancel(TENANT, USER, request.getId()));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void approvingAbsenceCreatesDatedCoverRequestsWithWorkInstructions() {
        LocalDate date = LocalDate.now().plusDays(1);
        TimeTable timetable = new TimeTable();
        timetable.setCode("TT");
        TimeTableSlot slot = new TimeTableSlot();
        slot.setId(17L);
        slot.setTimeTableRef(timetable);
        slot.setDayOfWeek(date.getDayOfWeek());
        slot.setStartTime(LocalTime.of(8, 0));
        slot.setEndTime(LocalTime.of(9, 0));
        slot.setRoom("R1");
        slot.setTeacher("TCH-1");
        when(slotRepository.findForTeacher(eq(TENANT), eq("TCH-1"), any(), any())).thenReturn(List.of(slot));

        TeacherAbsenceRequest request = pendingRequest(date);
        request.setCoverWork("Use the assigned exercise.");
        when(absenceRepository.findByTenantAndId(TENANT, request.getId())).thenReturn(Optional.of(request));
        when(replacementRepository.findByTenantAndTimetableCode(TENANT, "TT")).thenReturn(List.of());
        when(replacementRepository.save(any(TimetableReplacementRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.approve(TENANT, request.getId(), "school-life");

        var replacement = forClass(TimetableReplacementRequest.class);
        verify(replacementRepository).save(replacement.capture());
        assertEquals(date, replacement.getValue().getReplacementDate());
        assertEquals("Use the assigned exercise.", replacement.getValue().getCoverWork());
        assertEquals("Cover requested for approved teacher unavailability.", replacement.getValue().getReason());
        assertEquals("TCH-1", slot.getTeacher());
    }

    private static TeacherAbsenceRequest pendingRequest(LocalDate date) {
        return TeacherAbsenceRequest.builder()
                .id(1L)
                .tenant(TENANT)
                .teacherCode("TCH-1")
                .dateFrom(date)
                .dateUntil(date)
                .category(IEnumTeacherAbsenceCategory.Types.TRAINING)
                .status(IEnumTeacherAbsenceStatus.Types.PENDING_APPROVAL)
                .requestedBy(USER)
                .requestedAt(LocalDateTime.now())
                .build();
    }
}
