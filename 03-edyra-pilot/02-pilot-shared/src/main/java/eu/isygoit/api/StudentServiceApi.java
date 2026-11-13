package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StatusChangeDto;
import eu.isygoit.dto.data.StatusTransitionOptionDto;
import eu.isygoit.dto.data.StatusTransitionRequestDto;
import eu.isygoit.dto.data.StudentMinDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * CRUD API for {@link eu.isygoit.model.Student}.
 * <p>
 * Mirrors {@link InstitutionServiceApi} for consistency across the pilot domain.
 */
public interface StudentServiceApi extends IMappedCrudApi<Long, StudentMinDto, StudentDto> {

    @Operation(summary = "Get the locations of all students",
            description = "Address (street, city, postal code, country) and, when the city is a known one, the city "
                    + "centroid of every student of the tenant that has a city. Feeds the dashboard map.")
    @ApiResponse(responseCode = "200", description = "Student locations retrieved successfully",
            content = @Content(schema = @Schema(implementation = AddressMapDto.class)))
    @GetMapping(path = "/locations", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AddressMapDto>> getStudentLocations();

    @Operation(summary = "Statuses a student can move to",
            description = "The statuses the school may move the student to from the current one, each with what "
                    + "blocks it right now (empty blockers = possible now).")
    @GetMapping(path = "/{id}/transitions", produces = MediaType.APPLICATION_JSON_VALUE)
    List<StatusTransitionOptionDto> transitions(@PathVariable("id") Long id);

    @Operation(summary = "Change the status of a student",
            description = "Moves the student to another status through the workflow: allowed transition, required "
                    + "reason, preconditions. Leaving statuses also close the open enrollments. The generic "
                    + "update never changes the status.")
    @PostMapping(path = "/{id}/transition", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    StudentDto transition(@PathVariable("id") Long id, @RequestBody StatusTransitionRequestDto request);

    @Operation(summary = "Status history of a student", description = "Most recent change first.")
    @GetMapping(path = "/{id}/history", produces = MediaType.APPLICATION_JSON_VALUE)
    List<StatusChangeDto> history(@PathVariable("id") Long id);

    @Operation(summary = "Enrollments of a student",
            description = "Every enrollment of the student, all school years and statuses, with its payments and "
                    + "class assignments, most recent registration first.")
    @GetMapping(path = "/{id}/enrollments", produces = MediaType.APPLICATION_JSON_VALUE)
    List<eu.isygoit.dto.data.EnrollmentDto> enrollments(@PathVariable("id") Long id);

    @Operation(summary = "List the active students of some classes",
            description = "Code, name and class of every active student enrolled in one of the given classes "
                    + "(class business codes), ordered by last name, first name. Feeds pick-lists; a student in "
                    + "several of the classes appears once per class.")
    @GetMapping(path = "/lookup", produces = MediaType.APPLICATION_JSON_VALUE)
    List<eu.isygoit.dto.data.StudentLookupDto> lookupByClasses(
            @org.springframework.web.bind.annotation.RequestParam("classes") List<String> classes);
}