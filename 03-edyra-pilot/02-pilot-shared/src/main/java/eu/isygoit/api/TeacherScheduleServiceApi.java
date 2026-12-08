package eu.isygoit.api;

import eu.isygoit.dto.data.TeacherDayDto;
import eu.isygoit.dto.data.TeacherCoverRosterDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.dto.data.TeacherEventsDto;
import eu.isygoit.dto.data.TeacherScheduleConflictOptionsDto;
import eu.isygoit.dto.data.TeacherScheduleConflictRequestDto;
import eu.isygoit.dto.data.TeacherScheduleConflictResultDto;
import eu.isygoit.dto.data.TeacherWeekDto;
import eu.isygoit.dto.data.TeacherClassPageDto;
import eu.isygoit.dto.data.TeacherClassDetailsDto;
import eu.isygoit.dto.data.TeacherStudentFileDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * The signed-in teacher's own agenda. The teacher is resolved from the request context (never a parameter); the
 * answer is 404 when the user is not linked to an active teacher.
 */
public interface TeacherScheduleServiceApi {

    /**
     * Lessons of the day from the published timetables. {@code date} defaults to today.
     */
    @GetMapping(path = "/day", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherDayDto> getMyDay(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    /**
     * Published timetable for the Monday-based week containing {@code date}.
     */
    @GetMapping(path = "/week", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherWeekDto> getMyWeek(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    @GetMapping(path = "/classes", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherClassPageDto> getMyClasses(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "level", required = false) String level,
            @RequestParam(name = "subject", required = false) String subject,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size);

    @GetMapping(path = "/classes/{classCode}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherClassDetailsDto> getMyClass(
            @PathVariable("classCode") String classCode);

    @GetMapping(path = "/classes/{classCode}/students/{studentCode}/file",
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherStudentFileDto> getMyStudentFile(
            @PathVariable("classCode") String classCode,
            @PathVariable("studentCode") String studentCode);

    @GetMapping(path = "/covers/{slotId}/roster", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherCoverRosterDto> getMyCoverRoster(
            @PathVariable("slotId") Long slotId,
            @RequestParam(name = "date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    @GetMapping(path = "/covers/{slotId}/owner-plan-lesson", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonDto> getMyCoverPlanLesson(
            @PathVariable("slotId") Long slotId,
            @RequestParam(name = "date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    /**
     * Calendar events from {@code from} (default today) over {@code days} days (default 7, 1..31).
     */
    @GetMapping(path = "/events", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherEventsDto> getMyEvents(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "days", required = false) Integer days);

    @GetMapping(path = "/conflicts/options", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherScheduleConflictOptionsDto> getMyConflictOptions();

    @PostMapping(path = "/conflicts/check", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherScheduleConflictResultDto> checkMyConflicts(
            @RequestBody TeacherScheduleConflictRequestDto request);
}
