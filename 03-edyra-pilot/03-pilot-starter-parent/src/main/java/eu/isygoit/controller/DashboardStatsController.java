package eu.isygoit.controller;

import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.com.rest.controller.ResponseFactory;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.*;
import eu.isygoit.service.DashboardKpiCatalog;
import eu.isygoit.service.DashboardStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@Tag(name = "Dashboard Stats", description = "Endpoints exposing aggregated dashboard statistics for school directors")
@RequestMapping(path = "/api/v1/private/dashboard/stats", produces = MediaType.APPLICATION_JSON_VALUE)
public class DashboardStatsController extends ControllerUtils implements DashboardStatsServiceApi {

    @Autowired
    private DashboardStatsService dashboardStatsService;

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<ExecutiveOverviewStatsDto>> getExecutiveOverview() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        ExecutiveOverviewStatsDto data = dashboardStatsService.getExecutiveOverview(tenant);
        return ResponseFactory.responseOk(createEnvelope(
                data, "Current", "edyra.pilot.dashboard.kpi.period.executiveOverview",
                data.getAttendancePeriodStart(), data.getAttendancePeriodEnd(),
                DashboardKpiCatalog.executiveOverview()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentStatsDto>> getEnrollmentStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = from != null ? from : today.withDayOfYear(1);
        LocalDate endDate = to != null ? to : today;
        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest().<DashboardResponseEnvelopeDto<EnrollmentStatsDto>>build();
        }
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        EnrollmentStatsDto data = dashboardStatsService.getEnrollmentStats(tenant, startDate, endDate);
        return ResponseFactory.responseOk(createEnvelope(data, startDate + " to " + endDate,
                "edyra.pilot.dashboard.kpi.period.selectedRange", startDate, endDate,
                DashboardKpiCatalog.enrollment()));
    }

    @Override
    //@PreAuthorize("hasAnyRole('DIRECTOR', 'ADMIN')")
    public ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentCapacityReportDto>> getEnrollmentCapacity(
            @RequestParam(name = "schoolYear") String schoolYear) {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        EnrollmentCapacityReportDto data = dashboardStatsService.getEnrollmentCapacity(tenant, schoolYear);
        return ResponseFactory.responseOk(createEnvelope(data, schoolYear,
                "edyra.pilot.dashboard.kpi.period.selectedRange", null, null, List.of()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<AcademicStatsDto>> getAcademicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        AcademicStatsDto data = dashboardStatsService.getAcademicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, "Current",
                "edyra.pilot.dashboard.kpi.period.snapshot", null, null, DashboardKpiCatalog.academic()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<FinanceStatsDto>> getFinanceStats(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = from != null ? from : today.withDayOfYear(1);
        LocalDate endDate = to != null ? to : today;
        if (startDate.isAfter(endDate)) {
            return ResponseEntity.badRequest().<DashboardResponseEnvelopeDto<FinanceStatsDto>>build();
        }
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        FinanceStatsDto data = dashboardStatsService.getFinanceStats(tenant, startDate, endDate);
        return ResponseFactory.responseOk(createEnvelope(data, startDate + " to " + endDate,
                "edyra.pilot.dashboard.kpi.period.selectedRange", startDate, endDate,
                DashboardKpiCatalog.finance()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<FinanceComparisonDto>> getFinanceComparison(
            @RequestParam Integer budgetYear,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        if (budgetYear == null || budgetYear < 1 || from == null || to == null || from.isAfter(to)) {
            return ResponseEntity.badRequest().<DashboardResponseEnvelopeDto<FinanceComparisonDto>>build();
        }
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        FinanceComparisonDto data = dashboardStatsService.getFinanceComparison(tenant, budgetYear, from, to);
        return ResponseFactory.responseOk(createEnvelope(data, from + " to " + to,
                "edyra.pilot.dashboard.kpi.period.selectedRange", from, to,
                DashboardKpiCatalog.financeComparison()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffStatsDto>> getStaffStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        StaffStatsDto data = dashboardStatsService.getStaffStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, "Current",
                "edyra.pilot.dashboard.kpi.period.snapshot", null, null, DashboardKpiCatalog.staff()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<OperationsStatsDto>> getOperationsStats(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "6") int size) {
        if (page < 0 || size < 1 || size > OperationsStatsDto.MAX_RECENT_ACTIVITIES_PAGE_SIZE) {
            return ResponseEntity.badRequest().build();
        }
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        OperationsStatsDto data = dashboardStatsService.getOperationsStats(tenant, page, size);
        return ResponseFactory.responseOk(createEnvelope(data, "Current",
                "edyra.pilot.dashboard.kpi.period.snapshot", null, null, DashboardKpiCatalog.operations()));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StudentGeographicStatsDto>> getStudentGeographicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        StudentGeographicStatsDto data = dashboardStatsService.getStudentGeographicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, "Current",
                "edyra.pilot.dashboard.kpi.period.snapshot", null, null,
                DashboardKpiCatalog.geography("edyra.pilot.dashboard.kpi.metric.studentsByLocation",
                        "management", "StudentRepository.findLocationCountsByTenant",
                        "tenant=current; city is not NULL/blank",
                        "city is NULL or blank")));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<TeacherGeographicStatsDto>> getTeacherGeographicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        TeacherGeographicStatsDto data = dashboardStatsService.getTeacherGeographicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, "Current",
                "edyra.pilot.dashboard.kpi.period.snapshot", null, null,
                DashboardKpiCatalog.geography("edyra.pilot.dashboard.kpi.metric.teachersByLocation",
                        "management", "TeacherRepository.findLocationCountsByTenant",
                        "tenant=current; linked staff.city is not NULL/blank",
                        "linked staff.city is NULL or blank")));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffGeographicStatsDto>> getStaffGeographicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        StaffGeographicStatsDto data = dashboardStatsService.getStaffGeographicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, "Current",
                "edyra.pilot.dashboard.kpi.period.snapshot", null, null,
                DashboardKpiCatalog.geography("edyra.pilot.dashboard.kpi.metric.staffByLocation",
                        "management", "StaffRepository.findNonTeacherLocationCountsByTenant",
                        "tenant=current; role != TEACHER; city is not NULL/blank",
                        "role=TEACHER or NULL; city is NULL or blank")));
    }

    private <T> DashboardResponseEnvelopeDto<T> createEnvelope(
            T data,
            String period,
            String periodLabelKey,
            LocalDate periodStart,
            LocalDate periodEnd,
            List<DashboardKpiDefinitionDto> definitions) {
        return DashboardResponseEnvelopeDto.<T>builder()
                .data(data)
                .period(period)
                .periodLabelKey(periodLabelKey)
                .periodStart(periodStart)
                .periodEnd(periodEnd)
                .generatedAt(LocalDateTime.now())
                .warnings(new ArrayList<>())
                .kpiDefinitions(definitions)
                .build();
    }
}
