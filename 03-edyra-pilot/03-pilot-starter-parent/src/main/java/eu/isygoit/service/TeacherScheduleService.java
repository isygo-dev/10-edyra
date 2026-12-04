package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherEventDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.TimeTable;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.repository.TimeTableSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The signed-in teacher's agenda (US-010): lessons of a day from the published timetables, and own calendar events.
 *
 * <p>Rules:
 * <ul>
 *   <li>only {@code ACTIVE} (published) timetables and {@code SCHEDULED} slots count: drafts and cancelled slots
 *       never appear;</li>
 *   <li>a slot applies on {@code date} when the day of week matches and the date lies within the timetable's
 *       start/end dates (an absent bound is open);</li>
 *   <li>week pattern: {@code DEFAULT} always applies; {@code A}/{@code B} alternate by week, week 1 (the Monday-based
 *       week of the timetable's start date) being {@code A}. Without a start date the pattern cannot be resolved: the
 *       lesson is kept and flagged;</li>
 *   <li>events are those the teacher owns (owner = staff code): participant strings are not interpreted.</li>
 * </ul>
 * The teacher is resolved through {@link TeacherContextService}; nothing is copied.
 */
@Service
@RequiredArgsConstructor
public class TeacherScheduleService {

    static final int NEXT_TEACHING_LOOKAHEAD_DAYS = 14;
    static final int DEFAULT_EVENT_DAYS = 7;
    static final int MAX_EVENT_DAYS = 31;

    private final TeacherContextService teacherContextService;
    private final TimeTableSlotRepository slotRepository;
    private final CalendarEventRepository eventRepository;

    /**
     * @return the day, or empty when the user is not linked to an active teacher
     */
    @Transactional(readOnly = true)
    public Optional<TeacherDayDto> getDay(String tenant, String user, LocalDate date) {
        return linkedTeacher(tenant, user).map(teacher -> {
            List<TimeTableSlot> slots = slotRepository.findForTeacher(tenant, teacher.getTeacherCode(),
                    IEnumTimetableStatus.Types.ACTIVE, IEnumTimeSlotStatus.Types.SCHEDULED);
            List<TeacherLessonDto> lessons = lessonsOn(slots, date);
            return TeacherDayDto.builder()
                    .date(date)
                    .lessons(lessons)
                    .nextTeachingDate(lessons.isEmpty() ? nextTeachingDate(slots, date) : null)
                    .generatedAt(LocalDateTime.now())
                    .build();
        });
    }

    /**
     * @return the events, or empty when the user is not linked to an active teacher
     */
    @Transactional(readOnly = true)
    public Optional<TeacherEventsDto> getEvents(String tenant, String user, LocalDate from, Integer days) {
        return linkedTeacher(tenant, user).map(teacher -> {
            int span = days == null ? DEFAULT_EVENT_DAYS : Math.max(1, Math.min(MAX_EVENT_DAYS, days));
            LocalDate to = from.plusDays(span - 1L);
            List<TeacherEventDto> events = eventRepository
                    .findOwnedBetween(tenant, teacher.getStaffCode(), from.atStartOfDay(), to.plusDays(1).atStartOfDay())
                    .stream()
                    .map(TeacherScheduleService::toDto)
                    .toList();
            return TeacherEventsDto.builder().from(from).to(to).events(events).generatedAt(LocalDateTime.now()).build();
        });
    }

    private Optional<TeacherContextDto> linkedTeacher(String tenant, String user) {
        TeacherContextDto context = teacherContextService.resolve(tenant, user);
        return context.getStatus() == IEnumTeacherLinkStatus.Types.LINKED ? Optional.of(context) : Optional.empty();
    }

    // ------------------------------------------------------------------ pure rules (unit tested)

    static List<TeacherLessonDto> lessonsOn(List<TimeTableSlot> slots, LocalDate date) {
        return slots.stream()
                .filter(slot -> slot.getDayOfWeek() == date.getDayOfWeek())
                .filter(slot -> slot.getTimeTableRef() != null && withinTimetable(slot.getTimeTableRef(), date))
                .filter(slot -> slot.getStartTime() != null && slot.getEndTime() != null)
                .map(slot -> toLesson(slot, date))
                .filter(java.util.Objects::nonNull)
                .sorted(Comparator.comparing(TeacherLessonDto::getStartTime)
                        .thenComparing(TeacherLessonDto::getEndTime))
                .toList();
    }

    static LocalDate nextTeachingDate(List<TimeTableSlot> slots, LocalDate after) {
        for (int i = 1; i <= NEXT_TEACHING_LOOKAHEAD_DAYS; i++) {
            LocalDate candidate = after.plusDays(i);
            if (!lessonsOn(slots, candidate).isEmpty()) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean withinTimetable(TimeTable timetable, LocalDate date) {
        return (timetable.getStartDate() == null || !date.isBefore(timetable.getStartDate()))
                && (timetable.getEndDate() == null || !date.isAfter(timetable.getEndDate()));
    }

    /** {@code null} when the slot does not apply on {@code date} (the other week of an A/B pattern). */
    private static TeacherLessonDto toLesson(TimeTableSlot slot, LocalDate date) {
        String pattern = slot.getWeekPattern() == null || slot.getWeekPattern().isBlank()
                ? "DEFAULT" : slot.getWeekPattern().trim().toUpperCase();
        boolean resolved = true;
        if (!"DEFAULT".equals(pattern)) {
            LocalDate anchor = slot.getTimeTableRef().getStartDate();
            if (anchor == null) {
                resolved = false;
            } else {
                boolean weekA = weekIndex(anchor, date) % 2 == 0;
                if (("A".equals(pattern) && !weekA) || ("B".equals(pattern) && weekA)) {
                    return null;
                }
            }
        }
        TimeTable timetable = slot.getTimeTableRef();
        return TeacherLessonDto.builder()
                .slotId(slot.getId())
                .timetableCode(timetable.getCode())
                .classCode(timetable.getSchoolClass())
                .className(timetable.getSchoolClassRef() == null ? null : timetable.getSchoolClassRef().getName())
                .subjectCode(slot.getSubject())
                .subjectName(slot.getSubjectRef() == null ? null : slot.getSubjectRef().getName())
                .roomCode(slot.getRoom())
                .roomName(slot.getRoomRef() == null ? null : slot.getRoomRef().getName())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .weekPattern(pattern)
                .weekPatternResolved(resolved)
                .build();
    }

    /** Whole Monday-based weeks between the week of {@code anchor} and the week of {@code date}. */
    static long weekIndex(LocalDate anchor, LocalDate date) {
        LocalDate anchorMonday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate dateMonday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return ChronoUnit.WEEKS.between(anchorMonday, dateMonday);
    }

    private static TeacherEventDto toDto(CalendarEvent event) {
        return TeacherEventDto.builder()
                .code(event.getCode())
                .title(event.getTitle())
                .category(event.getCategory())
                .startTime(event.getStartTime())
                .endTime(event.getEndTime())
                .allDay(Boolean.TRUE.equals(event.getAllDay()))
                .location(event.getLocation())
                .recurring(event.getRecurrenceRule() != null && !event.getRecurrenceRule().isBlank())
                .build();
    }
}
