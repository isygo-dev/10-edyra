package eu.isygoit.api;

import eu.isygoit.dto.data.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * REST contract for dashboard statistics.
 */
public interface DashboardStatsServiceApi {

    @Operation(summary = "Get executive overview statistics")
    @GetMapping(path = "/executive-overview", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<ExecutiveOverviewStatsDto>> getExecutiveOverview();

    @Operation(summary = "Get enrollment statistics")
    @GetMapping(path = "/enrollment", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentStatsDto>> getEnrollmentStats(
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    @Operation(summary = "Get enrollment and capacity statistics for a school year")
    @GetMapping(path = "/enrollment-capacity", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentCapacityReportDto>> getEnrollmentCapacity(
            @RequestParam(name = "schoolYear") String schoolYear);

    @Operation(summary = "Get academic performance statistics")
    @GetMapping(path = "/academic", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<AcademicStatsDto>> getAcademicStats();

    @Operation(summary = "Get finance and fees statistics")
    @GetMapping(path = "/finance", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<FinanceStatsDto>> getFinanceStats(
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    @Operation(summary = "Compare approved budget, realized expenses, and receipts for one exercise and period")
    @GetMapping(path = "/finance/comparison", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<FinanceComparisonDto>> getFinanceComparison(
            @RequestParam(name = "budgetYear") Integer budgetYear,
            @RequestParam(name = "from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to);

    @Operation(summary = "Get staff workload statistics")
    @GetMapping(path = "/staff", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<StaffStatsDto>> getStaffStats();

    @Operation(summary = "Get operations statistics and a page of recent activity")
    @GetMapping(path = "/operations", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<OperationsStatsDto>> getOperationsStats(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "6") int size);

    @Operation(summary = "Get student geographic distribution statistics")
    @GetMapping(path = "/geo/students", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<StudentGeographicStatsDto>> getStudentGeographicStats();

    @Operation(summary = "Get teacher geographic distribution statistics")
    @GetMapping(path = "/geo/teachers", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<TeacherGeographicStatsDto>> getTeacherGeographicStats();

    @Operation(summary = "Get staff geographic distribution statistics")
    @GetMapping(path = "/geo/staff", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<DashboardResponseEnvelopeDto<StaffGeographicStatsDto>> getStaffGeographicStats();
}