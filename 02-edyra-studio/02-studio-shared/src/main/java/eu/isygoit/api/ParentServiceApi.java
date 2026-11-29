package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * CRUD API for {@link eu.isygoit.model.Parent}.
 * <p>
 * Mirrors {@link InstitutionServiceApi} for consistency across the studio domain.
 */
public interface ParentServiceApi extends IMappedCrudApi<Long, ParentMinDto, ParentDto> {

    @Operation(summary = "Get the children of a parent",
            description = "The students that have this parent as father or mother in any of their family units.")
    @ApiResponse(responseCode = "200", description = "Children retrieved successfully",
            content = @Content(schema = @Schema(implementation = StudentMinDto.class)))
    @GetMapping(path = "/{id}/children", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<StudentMinDto>> getChildren(@PathVariable("id") Long id);
}
