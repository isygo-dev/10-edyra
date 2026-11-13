package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.dto.data.StatusChangeDto;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * CRUD API for enrollments plus their status workflow. The status of an enrollment is never changed through the
 * generic create/update: only {@link #transition} moves it, after checking the allowed transitions, the required
 * reason and the preconditions, and it keeps the history and the dependent objects (student status, class
 * assignments) consistent.
 */
public interface EnrollmentServiceApi extends IMappedCrudApi<Long, EnrollmentMinDto, EnrollmentDto> {

    /**
     * End of school year: moves every attending enrollment of the school year (code) to COMPLETED, the students
     * following through the usual rules. Enrollments that cannot move are left as they are and reported.
     */
    @PostMapping("/year/{schoolYear}/complete")
    eu.isygoit.dto.data.BulkTransitionResultDto completeYear(@PathVariable("schoolYear") String schoolYear);

    /** The statuses the enrollment may move to from its current one, each with what blocks it right now. */
    @GetMapping("/{id}/transitions")
    List<StatusTransitionOptionDto> transitions(@PathVariable("id") Long id);

    /** Moves the enrollment to another status and returns it. Refused with a coded reason when not allowed. */
    @PostMapping("/{id}/transition")
    EnrollmentDto transition(@PathVariable("id") Long id, @RequestBody StatusTransitionRequestDto request);

    /** Status history of the enrollment, most recent first. */
    @GetMapping("/{id}/history")
    List<StatusChangeDto> history(@PathVariable("id") Long id);
}
