package eu.isygoit.api;

import eu.isygoit.dto.data.TeacherCoverLessonPlanDto;
import eu.isygoit.dto.data.TeacherCoverLessonPlanUpdateDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

public interface TeacherCoverLessonPlanServiceApi {

    @GetMapping(path = "/{slotId}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherCoverLessonPlanDto> getMyPlan(
            @PathVariable("slotId") Long slotId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);

    @PutMapping(path = "/{slotId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherCoverLessonPlanDto> saveMyPlan(
            @PathVariable("slotId") Long slotId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestBody TeacherCoverLessonPlanUpdateDto request);
}
