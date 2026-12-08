package eu.isygoit.api;

import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonDeliveryDto;
import eu.isygoit.dto.data.TeacherReasonDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * The signed-in teacher's lesson diary (cahier de texte): what was actually taught, one entry per lesson.
 */
public interface TeacherLessonDiaryServiceApi {

    @GetMapping(path = "", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<StudioPageDto<TeacherLessonDeliveryDto>> findMyEntries(
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "classCode", required = false) String classCode,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size);

    /**
     * The entry of one lesson; 404 when none exists yet.
     */
    @GetMapping(path = "/lessons/{slotId}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonDeliveryDto> getMyEntry(
            @PathVariable("slotId") Long slotId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    /**
     * Creates or updates the entry of a lesson (one per slot and date; idempotent). A published entry stays
     * published and its revision increases. The lesson must be one of the teacher's and must have started.
     */
    @PutMapping(path = "/lessons/{slotId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonDeliveryDto> saveMyEntry(
            @PathVariable("slotId") Long slotId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestBody TeacherLessonDeliveryDto request);

    @PostMapping(path = "/{id}/publish", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonDeliveryDto> publishMyEntry(@PathVariable("id") Long id);

    /**
     * Hides a published entry from students and families; the record is kept for audit. A reason is required.
     */
    @PostMapping(path = "/{id}/withdraw", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonDeliveryDto> withdrawMyEntry(@PathVariable("id") Long id,
                                                             @RequestBody TeacherReasonDto request);
}
