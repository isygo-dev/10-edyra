package eu.isygoit.api;

import eu.isygoit.dto.dashboard.DashboardStatsDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * REST contract for dashboard statistics.
 * <p>
 * The implementation ({@code DashboardStatsServiceApi} for the {@code test} profile) is responsible
 * for providing the data. This interface only describes the HTTP surface.
 */
@Tag(name = "Dashboard Stats", description = "Endpoints exposing aggregated dashboard statistics")
@RequestMapping(path = "/api/dashboard/stats", produces = MediaType.APPLICATION_JSON_VALUE)
public interface DashboardStatsServiceApi {

    @Operation(summary = "Get the full aggregated dashboard snapshot",
            description = "Combines overview, academic, resource, performance, communication, "
                    + "enrollment, operational and geographic statistics into a single payload.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard statistics retrieved successfully",
                    content = @Content(schema = @Schema(implementation = DashboardStatsDto.class))),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping(path = "/", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getDashboardStats();

    @Operation(summary = "Get welcome/widget statistics",
            description = "Lightweight subset used by the welcome panel (students, pending tasks, attendance rate).")
    @ApiResponse(responseCode = "200", description = "Welcome statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/welcome", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getWelcomeStats();

    @Operation(summary = "Get overview statistics",
            description = "Global counters: total students, teachers, classes, incidents, pending tasks and attendance rate.")
    @ApiResponse(responseCode = "200", description = "Overview statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/overview", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getOverviewStats();

    @Operation(summary = "Get academic statistics",
            description = "Academic counters: active enrollments, subjects, timetables and rooms.")
    @ApiResponse(responseCode = "200", description = "Academic statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/academic", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getAcademicStats();

    @Operation(summary = "Get enrollment statistics",
            description = "Breakdown of enrollments grouped by status.")
    @ApiResponse(responseCode = "200", description = "Enrollment statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/enrollment", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getEnrollmentStats();

    @Operation(summary = "Get geographic statistics",
            description = "Breakdown of active students per city (approximate coordinates only, no exact addresses).")
    @ApiResponse(responseCode = "200", description = "Geographic statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/geographic", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getGeographicStats();

    @Operation(summary = "Get resource statistics",
            description = "Budget, staff, resource and compliance statistics including budget trends.")
    @ApiResponse(responseCode = "200", description = "Resource statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/resources", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getResourceStats();

    @Operation(summary = "Get performance statistics",
            description = "Performance trends, averages, active projects and KPI targets.")
    @ApiResponse(responseCode = "200", description = "Performance statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/performance", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getPerformanceStats();

    @Operation(summary = "Get communication statistics",
            description = "Communication counters: active surveys and sent messages.")
    @ApiResponse(responseCode = "200", description = "Communication statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/communication", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getCommunicationStats();

    @Operation(summary = "Get operational statistics",
            description = "Pending enrollment actions and most recent activities.")
    @ApiResponse(responseCode = "200", description = "Operational statistics retrieved successfully",
            content = @Content(schema = @Schema(implementation = DashboardStatsDto.class)))
    @GetMapping(path = "/operations", produces = MediaType.APPLICATION_JSON_VALUE)
    DashboardStatsDto getOperationalStats();
}