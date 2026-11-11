package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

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

    @Operation(summary = "List the active students of some classes",
            description = "Code, name and class of every active student enrolled in one of the given classes "
                    + "(class business codes), ordered by last name, first name. Feeds pick-lists; a student in "
                    + "several of the classes appears once per class.")
    @GetMapping(path = "/lookup", produces = MediaType.APPLICATION_JSON_VALUE)
    List<eu.isygoit.dto.data.StudentLookupDto> lookupByClasses(
            @org.springframework.web.bind.annotation.RequestParam("classes") List<String> classes);
}