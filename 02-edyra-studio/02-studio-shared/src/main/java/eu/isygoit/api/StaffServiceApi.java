package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.common.PaginatedResponseDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * CRUD API for {@link eu.isygoit.model.Staff}.
 * <p>
 * Mirrors {@link InstitutionServiceApi} for consistency across the studio domain.
 */
public interface StaffServiceApi extends IMappedCrudApi<Long, StaffMinDto, StaffDto> {

    @Operation(summary = "Find all teacher staff not linked to teacher",
            description = "Retrieves all objects with minimal data using Min DTO")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Successfully retrieved objects",
                    content = {@Content(mediaType = "application/json",
                            schema = @Schema(implementation = PaginatedResponseDto.class))}),
            @ApiResponse(responseCode = "401",
                    description = "Unauthorized - Invalid or missing JWT token",
                    content = @Content),
            @ApiResponse(responseCode = "403",
                    description = "Forbidden - Insufficient permissions",
                    content = @Content),
            @ApiResponse(responseCode = "400",
                    description = "Invalid pagination parameters",
                    content = @Content),
            @ApiResponse(responseCode = "500",
                    description = "Internal server error",
                    content = @Content)
    })
    @GetMapping(path = "/list/teacher")
    ResponseEntity<List<StaffMinDto>> findAllTeacherList(@RequestParam(name = "notLinked") boolean notLinked);
}