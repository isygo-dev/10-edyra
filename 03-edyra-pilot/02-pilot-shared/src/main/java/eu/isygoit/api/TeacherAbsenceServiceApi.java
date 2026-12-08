package eu.isygoit.api;

import eu.isygoit.dto.data.TeacherAbsenceDecisionDto;
import eu.isygoit.dto.data.TeacherAbsencePreviewDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestCreateDto;
import eu.isygoit.dto.data.TeacherAbsenceRequestDto;
import jakarta.validation.Valid;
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

public interface TeacherAbsenceServiceApi {

    @GetMapping(path = "/preview", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAbsencePreviewDto> preview(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("until") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate until);

    @PostMapping(path = "/requests", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAbsenceRequestDto> create(
            @Valid @RequestBody TeacherAbsenceRequestCreateDto request);

    @GetMapping(path = "/requests/mine", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<TeacherAbsenceRequestDto>> mine();

    @GetMapping(path = "/requests/pending", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<TeacherAbsenceRequestDto>> pending();

    @PostMapping(path = "/requests/{requestId}/approve", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAbsenceRequestDto> approve(@PathVariable("requestId") Long requestId);

    @PostMapping(path = "/requests/{requestId}/reject", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAbsenceRequestDto> reject(@PathVariable("requestId") Long requestId,
                                                     @Valid @RequestBody(required = false)
                                                     TeacherAbsenceDecisionDto decision);

    @PostMapping(path = "/requests/{requestId}/cancel", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAbsenceRequestDto> cancel(@PathVariable("requestId") Long requestId);
}
