package eu.isygoit.api;

import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonPlanDto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The signed-in teacher's own lesson plans. A plan is private to its author; there is no way to read another
 * teacher's plan through this API.
 */
public interface TeacherLessonPlanServiceApi {

    @GetMapping(path = "", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<StudioPageDto<TeacherLessonPlanDto>> findMyPlans(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "subject", required = false) String subjectCode,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size);

    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonPlanDto> getMyPlan(@PathVariable("id") Long id);

    @PostMapping(path = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonPlanDto> createMyPlan(@RequestBody TeacherLessonPlanDto request);

    /**
     * Updates a plan; {@code request.version} must match the stored version, otherwise 409 (someone saved first).
     */
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonPlanDto> updateMyPlan(@PathVariable("id") Long id,
                                                      @RequestBody TeacherLessonPlanDto request);

    /**
     * New DRAFT plan (new id, version 1) copied from an existing one; the original is untouched.
     */
    @PostMapping(path = "/{id}/duplicate", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonPlanDto> duplicateMyPlan(@PathVariable("id") Long id);

    @PostMapping(path = "/{id}/archive", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonPlanDto> archiveMyPlan(@PathVariable("id") Long id);

    @PostMapping(path = "/{id}/restore", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherLessonPlanDto> restoreMyPlan(@PathVariable("id") Long id);
}
