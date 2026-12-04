package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.Subject;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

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

    private TeacherScheduleService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TeacherScheduleService(contextService, slotRepository, eventRepository);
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
}
