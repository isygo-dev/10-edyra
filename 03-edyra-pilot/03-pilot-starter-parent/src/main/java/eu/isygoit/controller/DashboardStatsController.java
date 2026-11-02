package eu.isygoit.controller;

import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.com.rest.controller.ResponseFactory;
import eu.isygoit.com.rest.controller.impl.ControllerUtils;
import eu.isygoit.dto.data.*;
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
        return ResponseFactory.responseOk(createEnvelope(data, null));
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
        return ResponseFactory.responseOk(createEnvelope(data, startDate + " to " + endDate));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<AcademicStatsDto>> getAcademicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        AcademicStatsDto data = dashboardStatsService.getAcademicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, null));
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
        return ResponseFactory.responseOk(createEnvelope(data, startDate + " to " + endDate));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffStatsDto>> getStaffStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        StaffStatsDto data = dashboardStatsService.getStaffStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, null));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<OperationsStatsDto>> getOperationsStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        OperationsStatsDto data = dashboardStatsService.getOperationsStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, null));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StudentGeographicStatsDto>> getStudentGeographicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        StudentGeographicStatsDto data = dashboardStatsService.getStudentGeographicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, null));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<TeacherGeographicStatsDto>> getTeacherGeographicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        TeacherGeographicStatsDto data = dashboardStatsService.getTeacherGeographicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, null));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffGeographicStatsDto>> getStaffGeographicStats() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        StaffGeographicStatsDto data = dashboardStatsService.getStaffGeographicStats(tenant);
        return ResponseFactory.responseOk(createEnvelope(data, null));
    }

    private <T> DashboardResponseEnvelopeDto<T> createEnvelope(T data, String period) {
        return createEnvelope(data, period, new ArrayList<>());
    }

    private <T> DashboardResponseEnvelopeDto<T> createEnvelope(T data, String period, List<String> warnings) {
        return DashboardResponseEnvelopeDto.<T>builder()
                .data(data)
                .period(period != null ? period : "Current")
                .generatedAt(LocalDateTime.now())
                .warnings(warnings)
                .build();
    }
}
