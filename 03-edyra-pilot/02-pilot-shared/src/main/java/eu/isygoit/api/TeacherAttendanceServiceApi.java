package eu.isygoit.api;

import eu.isygoit.dto.data.TeacherAttendanceRosterDto;
import eu.isygoit.dto.data.TeacherAttendanceTrendDto;
import eu.isygoit.dto.data.TeacherAttendanceFollowUpCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionDecisionDto;
import eu.isygoit.dto.data.TeacherAttendanceSaveRequestDto;
import eu.isygoit.dto.data.TeacherAttendanceCorrectionRequestDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

public interface TeacherAttendanceServiceApi {

    @GetMapping(path = "/lessons/{slotId}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAttendanceRosterDto> getMyLessonAttendance(
            @PathVariable("slotId") Long slotId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    @PostMapping(path = "/lessons/{slotId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAttendanceRosterDto> saveMyLessonAttendance(
            @PathVariable("slotId") Long slotId,
            @RequestBody TeacherAttendanceSaveRequestDto request);

    @GetMapping(path = "/correction-requests/pending", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<TeacherAttendanceCorrectionRequestDto>> getPendingAttendanceCorrections();

    @PostMapping(path = "/correction-requests/{requestId}/decision",
            consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAttendanceCorrectionRequestDto> reviewAttendanceCorrection(
            @PathVariable("requestId") Long requestId,
            @RequestBody TeacherAttendanceCorrectionDecisionDto decision);

    @GetMapping(path = "/classes/{classCode}/trends", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAttendanceTrendDto> getMyClassAttendanceTrends(
            @PathVariable("classCode") String classCode,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    @GetMapping(path = "/classes/{classCode}/students/{studentCode}/trends",
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAttendanceTrendDto> getMyStudentAttendanceTrends(
            @PathVariable("classCode") String classCode,
            @PathVariable("studentCode") String studentCode,
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    @PostMapping(path = "/classes/{classCode}/follow-ups", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<WellbeingFollowUpDto> createMyClassAttendanceFollowUp(
            @PathVariable("classCode") String classCode,
            @RequestBody TeacherAttendanceFollowUpCreateDto request);
}
