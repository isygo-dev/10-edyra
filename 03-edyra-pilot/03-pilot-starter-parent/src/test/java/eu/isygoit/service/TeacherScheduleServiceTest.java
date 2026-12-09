package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.data.StudentLookupDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherScheduleConflictRequestDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.enums.IEnumTimetableReplacementStatus;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.Room;
import eu.isygoit.model.Subject;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableConfiguration;
import eu.isygoit.model.TimeTableDaySchedule;
import eu.isygoit.model.TimeTableBreak;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.model.TeacherAbsenceRequest;
import eu.isygoit.model.TimetableReplacementRequest;
import eu.isygoit.model.TimetableChangeHistory;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.repository.TimeTableConfigurationRepository;
import eu.isygoit.repository.TimeTableDayScheduleRepository;
import eu.isygoit.repository.TimeTableRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.repository.TeacherAbsenceRequestRepository;
import eu.isygoit.repository.TimetableChangeHistoryRepository;
import eu.isygoit.repository.RoomRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.repository.TimetableReplacementRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static eu.isygoit.enums.IEnumTimetableChangeType.Types.REPLACEMENT_APPROVED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

class TeacherScheduleServiceTest {

    private static final String TENANT = "SCHOOL";
    private static final String USER = "ACC1";
    /** A Monday. */
    private static final LocalDate MONDAY = LocalDate.parse("2026-02-09");

    @Mock
    private TeacherContextService contextService;
    @Mock
    private TimeTableSlotRepository slotRepository;
    @Mock
    private CalendarEventRepository eventRepository;
    @Mock
    private TimeTableRepository timetableRepository;
    @Mock
    private TimetableChangeHistoryRepository changeHistoryRepository;
    @Mock
    private TimeTableConfigurationRepository configurationRepository;
    @Mock
    private TimeTableDayScheduleRepository dayScheduleRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private SchoolYearRepository schoolYearRepository;
    @Mock
    private TimetableReplacementRequestRepository replacementRepository;
    @Mock
    private TeacherAbsenceRequestRepository absenceRepository;
    @Mock
    private IStudentService studentService;
    @Mock
    private StudentRepository studentRepository;

    private TeacherScheduleService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TeacherScheduleService(contextService, slotRepository, eventRepository, timetableRepository,
                changeHistoryRepository, configurationRepository, dayScheduleRepository,
                roomRepository, schoolYearRepository, absenceRepository, replacementRepository,
                studentService, studentRepository);
        when(contextService.resolve(TENANT, USER)).thenReturn(TeacherContextDto.builder()
                .status(IEnumTeacherLinkStatus.Types.LINKED).teacherCode("TCH1").staffCode("STF1").build());
    }

    @Test
    void lessonsOfTheDayAreSortedAndCarryClassSubjectRoom() {
        TimeTable tt = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(TENANT, "TCH1", IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(
                        slot(2L, tt, DayOfWeek.MONDAY, "10:00", "11:00", "DEFAULT", "PHY"),
                        slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH"),
                        slot(3L, tt, DayOfWeek.TUESDAY, "08:00", "09:00", "DEFAULT", "MATH")));

        TeacherDayDto day = service.getDay(TENANT, USER, MONDAY).orElseThrow();

        assertEquals(List.of(1L, 2L), day.getLessons().stream().map(TeacherLessonDto::getSlotId).toList());
        TeacherLessonDto first = day.getLessons().get(0);
        assertEquals("3B", first.getClassCode());
        assertEquals("Class 3B", first.getClassName());
        assertEquals("MATH", first.getSubjectCode());
        assertEquals("Mathematics", first.getSubjectName());
        assertNull(day.getNextTeachingDate());
    }

    @Test
    void classListFiltersAndPaginatesOnlyClassesFromTheTeachersPublishedSlots() {
        TimeTable class2A = timetable("TT-2A", "2A", "2025-09-01", "2026-06-30");
        class2A.getSchoolClassRef().setSchoolLevel("LEVEL-2");
        TimeTable class3B = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(
                        slot(1L, class2A, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "PHY"),
                        slot(2L, class3B, DayOfWeek.TUESDAY, "08:00", "09:00", "DEFAULT", "MATH")));
        when(studentService.lookupByClasses(TENANT, List.of("2A"))).thenReturn(List.of(
                StudentLookupDto.builder().code("STU1").classCode("2A").build()));
        when(studentService.lookupByClasses(TENANT, List.of("3B"))).thenReturn(List.of(
                StudentLookupDto.builder().code("STU2").classCode("3B").build(),
                StudentLookupDto.builder().code("STU3").classCode("3B").build()));

        var firstPage = service.getClasses(TENANT, USER, null, null, null, 0, 1).orElseThrow();
        var secondPage = service.getClasses(TENANT, USER, null, null, null, 1, 1).orElseThrow();
        var subjectMatches = service.getClasses(TENANT, USER, null, null, "Mathematics", 0, 20)
                .orElseThrow();
        var levelMatches = service.getClasses(TENANT, USER, null, "LEVEL-2", null, 0, 20).orElseThrow();
        var nameMatches = service.getClasses(TENANT, USER, "Class 2A", null, null, 0, 20).orElseThrow();

        assertEquals(2, firstPage.getTotalElements());
        assertEquals(2, firstPage.getTotalPages());
        assertNotNull(firstPage.getGeneratedAt());
        assertEquals("2A", firstPage.getClasses().get(0).getCode());
        assertEquals(1, firstPage.getClasses().get(0).getStudentCount());
        assertEquals("3B", secondPage.getClasses().get(0).getCode());
        assertEquals(2, secondPage.getClasses().get(0).getStudentCount());
        assertEquals(List.of("3B"), subjectMatches.getClasses().stream()
                .map(item -> item.getCode()).toList());
        assertEquals(List.of("2A"), levelMatches.getClasses().stream()
                .map(item -> item.getCode()).toList());
        assertEquals(List.of("2A"), nameMatches.getClasses().stream()
                .map(item -> item.getCode()).toList());
        verify(studentService, times(3)).lookupByClasses(TENANT, List.of("2A"));
        verify(studentService, times(2)).lookupByClasses(TENANT, List.of("3B"));
    }

    @Test
    void classSheetDoesNotRevealAClassOutsideTheTeachersPublishedSlots() {
        TimeTable class3B = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(slot(1L, class3B, DayOfWeek.MONDAY,
                        "08:00", "09:00", "DEFAULT", "MATH")));

        assertTrue(service.getClassDetails(TENANT, USER, "4A").isEmpty());
        verify(studentService, never()).lookupByClasses(any(), any());
    }

    @Test
    void studentFileReturnsOnlyTeacherRelevantFieldsForAnEnrolledStudentInMyClass() {
        TimeTable class3B = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(slot(1L, class3B, DayOfWeek.MONDAY,
                        "08:00", "09:00", "DEFAULT", "MATH")));
        eu.isygoit.model.Parent guardian = eu.isygoit.model.Parent.builder()
                .tenant(TENANT)
                .code("PRT1")
                .firstName("Alex")
                .lastName("Guardian")
                .email("guardian@example.test")
                .status(eu.isygoit.enums.IEnumEnabledBinaryStatus.Types.ENABLED)
                .build();
        eu.isygoit.model.StudentParentLink family = eu.isygoit.model.StudentParentLink.builder()
                .father("PRT1")
                .fatherRef(guardian)
                .legalGuardian(eu.isygoit.enums.IEnumParentSelection.Types.FATHER)
                .primaryContact(eu.isygoit.enums.IEnumParentSelection.Types.FATHER)
                .emergencyContact(eu.isygoit.enums.IEnumParentSelection.Types.FATHER)
                .build();
        when(studentRepository.findTeacherFileByClassAndCode(
                TENANT, "3B", "STU1", eu.isygoit.enums.IEnumStudentStatus.Types.ENROLLED))
                .thenReturn(Optional.of(eu.isygoit.model.Student.builder()
                        .code("STU1")
                        .firstName("Sam")
                        .lastName("Student")
                        .birthDate(LocalDate.of(2013, 4, 12))
                        .hasSpecialNeeds(true)
                        .parents(List.of(family))
                        .build()));
        when(studentService.lookupByClasses(TENANT, List.of("3B"))).thenReturn(List.of(
                StudentLookupDto.builder().code("STU1").classCode("3B").build()));

        var file = service.getStudentFile(TENANT, USER, "3B", "STU1").orElseThrow();

        assertEquals("STU1", file.getStudentCode());
        assertEquals("Sam", file.getFirstName());
        assertEquals(LocalDate.of(2013, 4, 12), file.getBirthDate());
        assertTrue(file.isTeacherAccommodationsFlag());
        assertEquals(List.of("3B"), file.getClasses().stream().map(item -> item.getCode()).toList());
        assertEquals(1, file.getGuardians().size());
        assertEquals("guardian@example.test", file.getGuardians().get(0).getEmail());
        assertTrue(file.getGuardians().get(0).isPrimaryContact());
        assertTrue(file.getGuardians().get(0).isEmergencyContact());
        assertNotNull(file.getGeneratedAt());
    }

    @Test
    void studentFileDoesNotLookUpStudentsOutsideTheTeachersPublishedClasses() {
        TimeTable class3B = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(slot(1L, class3B, DayOfWeek.MONDAY,
                        "08:00", "09:00", "DEFAULT", "MATH")));

        assertTrue(service.getStudentFile(TENANT, USER, "4A", "STU1").isEmpty());

        verify(studentRepository, never()).findTeacherFileByClassAndCode(any(), any(), any(), any());
        verify(studentService, never()).lookupByClasses(any(), any());
    }

    @Test
    void approvedAbsenceRemovesLessonsFromTheTeacherAgenda() {
        TimeTable tt = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH")));
        when(absenceRepository.findApprovedForTeacherBetween(TENANT, "TCH1", MONDAY,
                MONDAY.plusDays(TeacherScheduleService.NEXT_TEACHING_LOOKAHEAD_DAYS),
                IEnumTeacherAbsenceStatus.Types.APPROVED))
                .thenReturn(List.of(TeacherAbsenceRequest.builder()
                        .dateFrom(MONDAY)
                        .dateUntil(MONDAY)
                        .status(IEnumTeacherAbsenceStatus.Types.APPROVED)
                        .build()));

        TeacherDayDto day = service.getDay(TENANT, USER, MONDAY).orElseThrow();

        assertTrue(day.getLessons().isEmpty());
    }

    @Test
    void emptyDayReportsTheNextTeachingDate() {
        TimeTable tt = timetable("TT-3B", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(any(), any(), any(), any())).thenReturn(List.of(
                slot(1L, tt, DayOfWeek.WEDNESDAY, "08:00", "09:00", "DEFAULT", "MATH")));

        TeacherDayDto day = service.getDay(TENANT, USER, MONDAY).orElseThrow();

        assertTrue(day.getLessons().isEmpty());
        assertEquals(LocalDate.parse("2026-02-11"), day.getNextTeachingDate());
    }

    @Test
    void nothingToTeachWithinTwoWeeksGivesNoNextDate() {
        when(slotRepository.findForTeacher(any(), any(), any(), any())).thenReturn(List.of());

        TeacherDayDto day = service.getDay(TENANT, USER, MONDAY).orElseThrow();

        assertTrue(day.getLessons().isEmpty());
        assertNull(day.getNextTeachingDate());
    }

    @Test
    void timetableOutsideItsDatesDoesNotApply() {
        TimeTable tt = timetable("TT-OLD", "3B", "2025-09-01", "2026-01-31");
        assertTrue(TeacherScheduleService.lessonsOn(
                List.of(slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH")), MONDAY).isEmpty());
    }

    @Test
    void weekPatternAlternatesFromTheTimetableStartWeek() {
        // Timetable starts Monday 2026-02-02: that week is A, the next (02-09) is B.
        TimeTable tt = timetable("TT", "3B", "2026-02-02", "2026-06-30");
        TimeTableSlot a = slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "A", "MATH");
        TimeTableSlot b = slot(2L, tt, DayOfWeek.MONDAY, "09:00", "10:00", "B", "MATH");

        assertEquals(List.of(2L), TeacherScheduleService.lessonsOn(List.of(a, b), MONDAY).stream()
                .map(TeacherLessonDto::getSlotId).toList());
        assertEquals(List.of(1L), TeacherScheduleService.lessonsOn(List.of(a, b), MONDAY.minusWeeks(1)).stream()
                .map(TeacherLessonDto::getSlotId).toList());
        assertTrue(TeacherScheduleService.lessonsOn(List.of(a), MONDAY).isEmpty());
        assertTrue(TeacherScheduleService.lessonsOn(List.of(b), MONDAY).get(0).isWeekPatternResolved());
    }

    @Test
    void weekIndexUsesMondayBasedWeeks() {
        assertEquals(0, TeacherScheduleService.weekIndex(LocalDate.parse("2026-02-04"), LocalDate.parse("2026-02-08")));
        assertEquals(1, TeacherScheduleService.weekIndex(LocalDate.parse("2026-02-04"), LocalDate.parse("2026-02-09")));
    }

    @Test
    void weekStartsOnMondayAndLoadsPublishedSlotsOnce() {
        TimeTable tt = timetable("TT", "3B", "2026-02-02", "2026-06-30");
        TimeTableSlot mondayA = slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "A", "MATH");
        TimeTableSlot mondayB = slot(2L, tt, DayOfWeek.MONDAY, "09:00", "10:00", "B", "PHY");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(mondayA, mondayB));

        TeacherWeekDto week = service.getWeek(TENANT, USER, LocalDate.parse("2026-02-11")).orElseThrow();

        assertEquals(MONDAY, week.getFrom());
        assertEquals(MONDAY.plusDays(6), week.getTo());
        assertEquals(7, week.getDays().size());
        assertEquals(List.of(2L), week.getDays().get(0).getLessons().stream()
                .map(TeacherLessonDto::getSlotId).toList());
        verify(slotRepository).findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED);
    }

    @Test
    void approvedDatedCoverAppearsOnCoverTeacherDayWithoutChangingThePublishedSlot() {
        TimeTable tt = timetable("TT", "3B", null, null);
        TimeTableSlot coveredSlot = slot(17L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH");
        coveredSlot.setTeacher("TCH2");
        coveredSlot.setOwner("Teacher Two");
        TimetableReplacementRequest cover = replacement("TT", 17L, MONDAY, "TCH2", "TCH1", "R2");
        cover.setCoverWork("Use the assigned exercise.");
        when(replacementRepository.findApprovedForTeacherAndDate(TENANT, "TCH1", MONDAY,
                IEnumTimetableReplacementStatus.Types.APPROVED)).thenReturn(List.of(cover));
        when(slotRepository.findForCover(TENANT, "TT", 17L,
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(Optional.of(coveredSlot));

        TeacherDayDto day = service.getDay(TENANT, USER, MONDAY).orElseThrow();

        assertEquals(1, day.getLessons().size());
        assertTrue(day.getLessons().get(0).isCoverLesson());
        assertEquals("Teacher Two", day.getLessons().get(0).getCoverForTeacher());
        assertEquals("R2", day.getLessons().get(0).getRoomCode());
        assertEquals("Use the assigned exercise.", day.getLessons().get(0).getCoverWork());
        assertEquals("TCH2", coveredSlot.getTeacher());
    }

    @Test
    void originalTeacherCanReadTheLessonForAnApprovedCoverPlan() {
        TimeTable tt = timetable("TT", "3B", null, null);
        TimeTableSlot coveredSlot = slot(17L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH");
        coveredSlot.setTeacher("TCH1");
        TimetableReplacementRequest cover = replacement("TT", 17L, MONDAY, "TCH1", "TCH2", "R2");
        when(replacementRepository.findApprovedForTeacherAndDate(TENANT, "TCH1", MONDAY,
                IEnumTimetableReplacementStatus.Types.APPROVED)).thenReturn(List.of(cover));
        when(slotRepository.findForCover(TENANT, "TT", 17L,
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(Optional.of(coveredSlot));

        TeacherLessonDto lesson = service.getCoverPlanLesson(TENANT, USER, 17L, MONDAY).orElseThrow();

        assertEquals(17L, lesson.getSlotId());
        assertFalse(lesson.isCoverLesson());
        assertEquals("TCH1", coveredSlot.getTeacher());
    }

    @Test
    void approvedDatedCoverHidesTheOriginalTeachersLessonForThatDate() {
        TimeTable tt = timetable("TT", "3B", null, null);
        TimeTableSlot coveredSlot = slot(17L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH");
        coveredSlot.setTeacher("TCH1");
        TimetableReplacementRequest cover = replacement("TT", 17L, MONDAY, "TCH1", "TCH2", "R2");
        when(slotRepository.findForTeacher(TENANT, "TCH1",
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(List.of(coveredSlot));
        when(replacementRepository.findApprovedForTeacherAndDate(TENANT, "TCH1", MONDAY,
                IEnumTimetableReplacementStatus.Types.APPROVED)).thenReturn(List.of(cover));

        TeacherDayDto day = service.getDay(TENANT, USER, MONDAY).orElseThrow();

        assertTrue(day.getLessons().isEmpty());
    }

    @Test
    void coverRosterIsAvailableOnlyForTheApprovedCoverTeacherAndBeforeTheLessonEnds() {
        LocalDate coverDate = LocalDate.now().plusDays(1);
        TimeTable tt = timetable("TT", "3B", null, null);
        TimeTableSlot coveredSlot = slot(17L, tt, coverDate.getDayOfWeek(), "08:00", "09:00", "DEFAULT", "MATH");
        TimetableReplacementRequest cover = replacement("TT", 17L, coverDate, "TCH2", "TCH1", "R2");
        when(replacementRepository.findApprovedCover(TENANT, "TCH1", 17L, coverDate,
                IEnumTimetableReplacementStatus.Types.APPROVED)).thenReturn(Optional.of(cover));
        when(slotRepository.findForCover(TENANT, "TT", 17L,
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(Optional.of(coveredSlot));
        when(studentService.lookupByClasses(TENANT, List.of("3B"))).thenReturn(List.of(
                StudentLookupDto.builder().code("STU1").firstName("Ari").lastName("Smith")
                        .classCode("3B").build()));

        var roster = service.getCoverRoster(TENANT, USER, 17L, coverDate).orElseThrow();

        assertEquals("3B", roster.getClassCode());
        assertEquals("STU1", roster.getStudents().get(0).getCode());
    }

    @Test
    void coverRosterExpiresAfterTheAssignedDate() {
        LocalDate coverDate = LocalDate.now().minusDays(1);
        TimetableReplacementRequest cover = replacement("TT", 17L, coverDate, "TCH2", "TCH1", "R2");
        when(replacementRepository.findApprovedCover(TENANT, "TCH1", 17L, coverDate,
                IEnumTimetableReplacementStatus.Types.APPROVED)).thenReturn(Optional.of(cover));
        when(slotRepository.findForCover(TENANT, "TT", 17L,
                IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED))
                .thenReturn(Optional.of(slot(17L, timetable("TT", "3B", null, null), coverDate.getDayOfWeek(),
                        "08:00", "09:00", "DEFAULT", "MATH")));

        assertTrue(service.getCoverRoster(TENANT, USER, 17L, coverDate).isEmpty());
    }

    @Test
    void weekFlagsDraftForOneOfThePublishedTeacherClasses() {
        TimeTable tt = timetable("TT", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(any(), any(), eq(IEnumTimetableStatus.Types.ACTIVE), any()))
                .thenReturn(List.of(slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH")));
        when(timetableRepository.countDraftsForClasses(TENANT, List.of("3B"))).thenReturn(1L);

        TeacherWeekDto week = service.getWeek(TENANT, USER, MONDAY).orElseThrow();

        assertTrue(week.isTimetableUpdatePending());
    }

    @Test
    void replacementHistoryIsAttachedToChangedSlot() {
        TimeTable tt = timetable("TT", "3B", "2025-09-01", "2026-06-30");
        TimeTableSlot slot = slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH");
        when(slotRepository.findForTeacher(any(), any(), eq(IEnumTimetableStatus.Types.ACTIVE), any()))
                .thenReturn(List.of(slot));
        TimetableChangeHistory history = new TimetableChangeHistory();
        history.setSlotId(1L);
        history.setChangeType(REPLACEMENT_APPROVED);
        history.setPreviousTeacher("OLD-TEACHER");
        history.setPreviousRoom("OLD-ROOM");
        history.setChangedAt(LocalDateTime.parse("2026-02-08T12:00:00"));
        when(changeHistoryRepository.findByTenantAndTimetableCode(TENANT, "TT")).thenReturn(List.of(history));

        TeacherWeekDto week = service.getWeek(TENANT, USER, MONDAY).orElseThrow();
        TeacherLessonDto lesson = week.getDays().get(0).getLessons().get(0);

        assertTrue(lesson.isChanged());
        assertEquals("OLD-TEACHER", lesson.getPreviousTeacher());
        assertEquals("OLD-ROOM", lesson.getPreviousRoom());
        assertEquals(history.getChangedAt(), lesson.getChangedAt());
    }

    @Test
    void weekIncludesConfiguredBreaks() {
        TimeTable tt = timetable("TT", "3B", "2025-09-01", "2026-06-30");
        SchoolClass schoolClass = tt.getSchoolClassRef();
        schoolClass.setSchoolYear("2025-2026");
        TimeTableSlot slot = slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH");
        when(slotRepository.findForTeacher(any(), any(), eq(IEnumTimetableStatus.Types.ACTIVE), any()))
                .thenReturn(List.of(slot));
        TimeTableConfiguration configuration = new TimeTableConfiguration();
        configuration.setCode("CFG");
        when(configurationRepository.findSchoolWideByScope(TENANT, "2025-2026"))
                .thenReturn(Optional.of(configuration));
        TimeTableDaySchedule daySchedule = new TimeTableDaySchedule();
        daySchedule.setDayOfWeek(DayOfWeek.MONDAY);
        daySchedule.setActive(true);
        daySchedule.setWeekPattern("DEFAULT");
        daySchedule.setBreaks(List.of(new TimeTableBreak(
                LocalTime.parse("10:00"), LocalTime.parse("10:15"), TimeTableBreak.Type.RECESS)));
        when(dayScheduleRepository.findAllForConfiguration(TENANT, "CFG")).thenReturn(List.of(daySchedule));

        TeacherWeekDto week = service.getWeek(TENANT, USER, MONDAY).orElseThrow();

        assertEquals(1, week.getDays().get(0).getBreaks().size());
        assertEquals("RECESS", week.getDays().get(0).getBreaks().get(0).getType());
    }

    @Test
    void patternWithoutTimetableStartDateIsKeptButUnresolved() {
        TimeTable tt = timetable("TT", "3B", null, null);
        List<TeacherLessonDto> lessons = TeacherScheduleService.lessonsOn(
                List.of(slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "A", "MATH")), MONDAY);

        assertEquals(1, lessons.size());
        assertFalse(lessons.get(0).isWeekPatternResolved());
    }

    @Test
    void notLinkedUserHasNoAgenda() {
        when(contextService.resolve(TENANT, "stranger")).thenReturn(TeacherContextDto.builder()
                .status(IEnumTeacherLinkStatus.Types.NOT_LINKED).build());

        assertEquals(Optional.empty(), service.getDay(TENANT, "stranger", MONDAY));
        assertEquals(Optional.empty(), service.getEvents(TENANT, "stranger", MONDAY, 7));
    }

    @Test
    void eventsUseTheStaffCodeAndClampTheSpan() {
        CalendarEvent event = new CalendarEvent();
        event.setCode("EVT1");
        event.setTitle("Staff meeting");
        event.setStartTime(LocalDateTime.parse("2026-02-10T17:00:00"));
        event.setRecurrenceRule("FREQ=WEEKLY");
        when(eventRepository.findOwnedBetween(eq(TENANT), eq("STF1"), any(), any())).thenReturn(List.of(event));

        TeacherEventsDto events = service.getEvents(TENANT, USER, MONDAY, 500).orElseThrow();

        assertEquals(MONDAY.plusDays(30), events.getTo(), "days is clamped to 31");
        assertEquals(1, events.getEvents().size());
        assertEquals("Staff meeting", events.getEvents().get(0).getTitle());
        assertTrue(events.getEvents().get(0).isRecurring());
        assertEquals(MONDAY.plusDays(6), service.getEvents(TENANT, USER, MONDAY, null).orElseThrow().getTo(),
                "default span is 7 days");
    }

    @Test
    void teacherLessonOverlapIsAnOverridableConflict() {
        TimeTable tt = timetable("TT", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(any(), any(), any(), any())).thenReturn(List.of(
                slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH")));
        when(eventRepository.findRelevantForDailyBrief(any(), any(), any())).thenReturn(List.of());
        TeacherScheduleConflictRequestDto request = TeacherScheduleConflictRequestDto.builder()
                .date(MONDAY)
                .startTime(LocalTime.of(8, 30))
                .endTime(LocalTime.of(9, 30))
                .category(IEnumEventCategory.Types.MEETING)
                .build();

        var result = service.checkConflicts(TENANT, USER, request).orElseThrow();

        assertFalse(result.isNoConflicts());
        assertTrue(result.isCanProceed());
        assertEquals("TEACHER_TIMETABLE", result.getConflicts().get(0).getCode());
        assertFalse(result.getConflicts().get(0).isBlocking());
    }

    @Test
    void roomOccupiedByPublishedLessonIsBlocking() {
        TimeTable tt = timetable("TT", "3B", "2025-09-01", "2026-06-30");
        TimeTableSlot occupied = slot(1L, tt, DayOfWeek.MONDAY, "08:00", "09:00", "DEFAULT", "MATH");
        occupied.setRoom("R101");
        when(slotRepository.findForTeacher(any(), any(), any(), any())).thenReturn(List.of(occupied));
        when(slotRepository.findAllWithTimetableByTenantAndStatus(any(), any())).thenReturn(List.of(occupied));
        when(eventRepository.findRelevantForDailyBrief(any(), any(), any())).thenReturn(List.of());
        Room room = new Room();
        room.setCode("R101");
        room.setStatus(IEnumRoomStatus.Types.AVAILABLE);
        when(roomRepository.findByTenantAndCode(TENANT, "R101")).thenReturn(Optional.of(room));
        when(schoolYearRepository.findAllByTenant(TENANT)).thenReturn(List.of());
        TeacherScheduleConflictRequestDto request = TeacherScheduleConflictRequestDto.builder()
                .date(MONDAY)
                .startTime(LocalTime.of(8, 30))
                .endTime(LocalTime.of(9, 30))
                .category(IEnumEventCategory.Types.EXAM)
                .classCode("3B")
                .roomCode("R101")
                .build();

        var result = service.checkConflicts(TENANT, USER, request).orElseThrow();

        assertFalse(result.isCanProceed());
        assertTrue(result.getConflicts().stream().anyMatch(conflict ->
                "ROOM_OCCUPIED_TIMETABLE".equals(conflict.getCode()) && conflict.isBlocking()));
    }

    @Test
    void sameDayClassExamAndDailyLimitAreOverridableWarnings() {
        TimeTable tt = timetable("TT", "3B", "2025-09-01", "2026-06-30");
        when(slotRepository.findForTeacher(any(), any(), any(), any())).thenReturn(List.of(
                slot(1L, tt, DayOfWeek.TUESDAY, "08:00", "09:00", "DEFAULT", "MATH")));
        CalendarEvent existingExam = new CalendarEvent();
        existingExam.setTitle("Existing exam");
        existingExam.setCategory(IEnumEventCategory.Types.EXAM);
        existingExam.setClassCode("3B");
        existingExam.setOwner("STF2");
        existingExam.setStartTime(MONDAY.atTime(8, 0));
        existingExam.setEndTime(MONDAY.atTime(9, 0));
        when(eventRepository.findRelevantForDailyBrief(any(), any(), any())).thenReturn(List.of(existingExam));
        SchoolYear schoolYear = new SchoolYear();
        schoolYear.setCode("2025-2026");
        schoolYear.setStartDate(LocalDate.parse("2025-09-01"));
        schoolYear.setEndDate(LocalDate.parse("2026-06-30"));
        when(schoolYearRepository.findAllByTenant(TENANT)).thenReturn(List.of(schoolYear));
        TimeTableConfiguration configuration = new TimeTableConfiguration();
        configuration.setMaxDailyAssessments(1);
        when(configurationRepository.findSchoolWideByScope(TENANT, "2025-2026"))
                .thenReturn(Optional.of(configuration));
        when(slotRepository.findAllWithTimetableByTenantAndStatus(any(), any())).thenReturn(List.of());
        Room room = new Room();
        room.setCode("R101");
        room.setStatus(IEnumRoomStatus.Types.AVAILABLE);
        when(roomRepository.findByTenantAndCode(TENANT, "R101")).thenReturn(Optional.of(room));
        TeacherScheduleConflictRequestDto request = TeacherScheduleConflictRequestDto.builder()
                .date(MONDAY)
                .startTime(LocalTime.of(9, 0))
                .endTime(LocalTime.of(10, 0))
                .category(IEnumEventCategory.Types.EXAM)
                .classCode("3B")
                .roomCode("R101")
                .build();

        var result = service.checkConflicts(TENANT, USER, request).orElseThrow();

        assertTrue(result.isCanProceed());
        assertEquals(1, result.getExistingDailyAssessments());
        assertEquals(1, result.getMaxDailyAssessments());
        assertTrue(result.getConflicts().stream().anyMatch(conflict ->
                "CLASS_EXAM_SAME_DAY".equals(conflict.getCode()) && !conflict.isBlocking()));
        assertTrue(result.getConflicts().stream().anyMatch(conflict ->
                "DAILY_ASSESSMENT_LIMIT".equals(conflict.getCode()) && !conflict.isBlocking()));
    }

    // ---------------------------------------------------------------- fixtures

    private static TimeTable timetable(String code, String classCode, String start, String end) {
        TimeTable tt = new TimeTable();
        tt.setCode(code);
        tt.setSchoolClass(classCode);
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode(classCode);
        schoolClass.setName("Class " + classCode);
        tt.setSchoolClassRef(schoolClass);
        tt.setStartDate(start == null ? null : LocalDate.parse(start));
        tt.setEndDate(end == null ? null : LocalDate.parse(end));
        tt.setStatus(IEnumTimetableStatus.Types.ACTIVE);
        return tt;
    }

    private static TimeTableSlot slot(Long id, TimeTable tt, DayOfWeek day, String start, String end,
                                      String pattern, String subject) {
        TimeTableSlot slot = new TimeTableSlot();
        slot.setId(id);
        slot.setTimeTableRef(tt);
        slot.setDayOfWeek(day);
        slot.setStartTime(LocalTime.parse(start));
        slot.setEndTime(LocalTime.parse(end));
        slot.setWeekPattern(pattern);
        slot.setSubject(subject);
        Subject subjectRef = new Subject();
        subjectRef.setCode(subject);
        subjectRef.setName("MATH".equals(subject) ? "Mathematics" : "Physics");
        slot.setSubjectRef(subjectRef);
        slot.setStatus(IEnumTimeSlotStatus.Types.SCHEDULED);
        return slot;
    }

    private static TimetableReplacementRequest replacement(String timetableCode, Long slotId, LocalDate date,
                                                           String previousTeacher, String newTeacher, String newRoom) {
        TimetableReplacementRequest request = new TimetableReplacementRequest();
        request.setTimetableCode(timetableCode);
        request.setSlotId(slotId);
        request.setReplacementDate(date);
        request.setPreviousTeacher(previousTeacher);
        request.setNewTeacher(newTeacher);
        request.setNewRoom(newRoom);
        request.setStatus(IEnumTimetableReplacementStatus.Types.APPROVED);
        return request;
    }
}
