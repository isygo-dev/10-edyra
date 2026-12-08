package eu.isygoit.api;

import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherAssignmentDto;
import eu.isygoit.dto.data.TeacherReasonDto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * The signed-in teacher's homework. Publish-only: no student submissions in this release.
 */
public interface TeacherAssignmentServiceApi {

    @GetMapping(path = "", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<StudioPageDto<TeacherAssignmentDto>> findMyAssignments(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "classCode", required = false) String classCode,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size);

    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAssignmentDto> getMyAssignment(@PathVariable("id") Long id);

    @PostMapping(path = "", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAssignmentDto> createMyAssignment(@RequestBody TeacherAssignmentDto request);

    /**
     * Updates an assignment; {@code request.version} must match (409 otherwise). Changing the due date of a
     * published assignment keeps the previous date on the record. Closed and cancelled assignments are read-only.
     */
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAssignmentDto> updateMyAssignment(@PathVariable("id") Long id,
                                                            @RequestBody TeacherAssignmentDto request);

    @PostMapping(path = "/{id}/publish", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAssignmentDto> publishMyAssignment(@PathVariable("id") Long id);

    @PostMapping(path = "/{id}/close", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAssignmentDto> closeMyAssignment(@PathVariable("id") Long id);

    @PostMapping(path = "/{id}/cancel", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<TeacherAssignmentDto> cancelMyAssignment(@PathVariable("id") Long id,
                                                            @RequestBody TeacherReasonDto request);

    /**
     * Deletes a DRAFT assignment; a published one can only be closed or cancelled.
     */
    @DeleteMapping(path = "/{id}")
    ResponseEntity<Void> deleteMyAssignment(@PathVariable("id") Long id);
}
