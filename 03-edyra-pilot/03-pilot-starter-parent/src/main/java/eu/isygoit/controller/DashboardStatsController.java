package eu.isygoit.controller;

import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Fake REST controller for dashboard statistics.
 * <p>
 * hardcoded sample data with no dependency on the persistence layer,
 * {@code MockStore} or any other service bean.
 */
@Slf4j
@RestController
@Tag(name = "Dashboard Stats", description = "Endpoints exposing aggregated dashboard statistics")
@RequestMapping(path = "/api/v1/private/dashboard/stats", produces = MediaType.APPLICATION_JSON_VALUE)
public class DashboardStatsController implements DashboardStatsServiceApi {

    @Override
    public DashboardStatsDto getDashboardStats() {
        log.debug("Fake GET /api/dashboard/stats/");
        return DashboardStatsDto.builder()
                // Overview
                .totalStudents(1_248L)
                .totalTeachers(86L)
                .totalClasses(52L)
                .attendanceRate(93.4)
                .pendingTasks(17L)
                .activeIncidents(3L)
                // Academic
                .activeEnrollments(1_105L)
                .totalSubjects(74L)
                .activeTimetables(38L)
                .totalRooms(120L)
                // Resources
                .budgetUsedPercentage(68.2)
                .totalStaff(154L)
                .totalResources(412L)
                .complianceRate(91.5)
                .plannedBudget(new BigDecimal("4850000.00"))
                .actualBudget(new BigDecimal("3308700.00"))
                .budgetTrends(fakeBudgetTrends())
                // Performance
                .averageGrade(14.7)
                .averageSuccessRate(88.3)
                .activeProjects(12L)
                .activeKpis(9L)
                .performanceTrends(fakePerformanceTrends())
                .kpiTargets(fakeKpiTargets())
                // Communication
                .activeSurveys(4L)
                .sentMessages(2_317L)
                // Enrollment
                .enrollmentStatusBreakdown(fakeEnrollmentBreakdown())
                // Operations
                .pendingEnrollmentActions(fakePendingEnrollmentActions())
                .recentActivities(fakeRecentActivities())
                // Geography
                .studentLocationBreakdown(fakeStudentLocations())
                .build();
    }

    @Override
    public DashboardStatsDto getWelcomeStats() {
        log.debug("Fake GET /api/dashboard/stats/welcome");
        return DashboardStatsDto.builder()
                .totalStudents(1_248L)
                .pendingTasks(17L)
                .attendanceRate(93.4)
                .build();
    }

    @Override
    public DashboardStatsDto getOverviewStats() {
        log.debug("Fake GET /api/dashboard/stats/overview");
        return DashboardStatsDto.builder()
                .totalStudents(1_248L)
                .totalTeachers(86L)
                .totalClasses(52L)
                .activeIncidents(3L)
                .pendingTasks(17L)
                .attendanceRate(93.4)
                .build();
    }

    @Override
    public DashboardStatsDto getAcademicStats() {
        log.debug("Fake GET /api/dashboard/stats/academic");
        return DashboardStatsDto.builder()
                .activeEnrollments(1_105L)
                .totalSubjects(74L)
                .activeTimetables(38L)
                .totalRooms(120L)
                .build();
    }

    @Override
    public DashboardStatsDto getEnrollmentStats() {
        log.debug("Fake GET /api/dashboard/stats/enrollment");
        return DashboardStatsDto.builder()
                .enrollmentStatusBreakdown(fakeEnrollmentBreakdown())
                .build();
    }

    @Override
    public DashboardStatsDto getGeographicStats() {
        log.debug("Fake GET /api/dashboard/stats/geographic");
        return DashboardStatsDto.builder()
                .studentLocationBreakdown(fakeStudentLocations())
                .build();
    }

    @Override
    public DashboardStatsDto getResourceStats() {
        log.debug("Fake GET /api/dashboard/stats/resources");
        return DashboardStatsDto.builder()
                .budgetUsedPercentage(68.2)
                .totalStaff(154L)
                .totalResources(412L)
                .complianceRate(91.5)
                .plannedBudget(new BigDecimal("4850000.00"))
                .actualBudget(new BigDecimal("3308700.00"))
                .budgetTrends(fakeBudgetTrends())
                .build();
    }

    @Override
    public DashboardStatsDto getPerformanceStats() {
        log.debug("Fake GET /api/dashboard/stats/performance");
        return DashboardStatsDto.builder()
                .averageGrade(14.7)
                .averageSuccessRate(88.3)
                .activeProjects(12L)
                .activeKpis(9L)
                .performanceTrends(fakePerformanceTrends())
                .kpiTargets(fakeKpiTargets())
                .build();
    }

    @Override
    public DashboardStatsDto getCommunicationStats() {
        log.debug("Fake GET /api/dashboard/stats/communication");
        return DashboardStatsDto.builder()
                .activeSurveys(4L)
                .sentMessages(2_317L)
                .build();
    }

    @Override
    public DashboardStatsDto getOperationalStats() {
        log.debug("Fake GET /api/dashboard/stats/operations");
        return DashboardStatsDto.builder()
                .pendingEnrollmentActions(fakePendingEnrollmentActions())
                .recentActivities(fakeRecentActivities())
                .build();
    }

    // ------------------------------------------------------------------
    // Fake data builders
    // ------------------------------------------------------------------

    private List<DashboardStatsDto.EnrollmentStatusCount> fakeEnrollmentBreakdown() {
        return List.of(
                DashboardStatsDto.EnrollmentStatusCount.builder().status("PRE_ENROLLED").count(42L).build(),
                DashboardStatsDto.EnrollmentStatusCount.builder().status("PROMISE").count(18L).build(),
                DashboardStatsDto.EnrollmentStatusCount.builder().status("WAITING_LIST").count(9L).build(),
                DashboardStatsDto.EnrollmentStatusCount.builder().status("PARTIALLY_PAID").count(63L).build(),
                DashboardStatsDto.EnrollmentStatusCount.builder().status("PAID").count(820L).build(),
                DashboardStatsDto.EnrollmentStatusCount.builder().status("CONFIRMED").count(285L).build(),
                DashboardStatsDto.EnrollmentStatusCount.builder().status("CANCELLED").count(11L).build());
    }

    private List<DashboardStatsDto.StudentLocationCount> fakeStudentLocations() {
        return List.of(
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Bordeaux").postalCode("33000").country("France")
                        .latitude(44.8378).longitude(-0.5792).count(412L).build(),
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Mérignac").postalCode("33700").country("France")
                        .latitude(44.8430).longitude(-0.6450).count(208L).build(),
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Pessac").postalCode("33600").country("France")
                        .latitude(44.8060).longitude(-0.6320).count(187L).build(),
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Talence").postalCode("33400").country("France")
                        .latitude(44.8040).longitude(-0.5910).count(163L).build(),
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Bègles").postalCode("33130").country("France")
                        .latitude(44.8070).longitude(-0.5500).count(121L).build(),
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Le Bouscat").postalCode("33110").country("France")
                        .latitude(44.8660).longitude(-0.5980).count(96L).build(),
                DashboardStatsDto.StudentLocationCount.builder()
                        .city("Other").postalCode("").country("France")
                        .latitude(null).longitude(null).count(61L).build());
    }

    private List<DashboardStatsDto.BudgetTrend> fakeBudgetTrends() {
        return List.of(
                DashboardStatsDto.BudgetTrend.builder()
                        .year(2022)
                        .plannedAmount(new BigDecimal("3200000.00"))
                        .actualAmount(new BigDecimal("2980000.00"))
                        .build(),
                DashboardStatsDto.BudgetTrend.builder()
                        .year(2023)
                        .plannedAmount(new BigDecimal("3850000.00"))
                        .actualAmount(new BigDecimal("3610000.00"))
                        .build(),
                DashboardStatsDto.BudgetTrend.builder()
                        .year(2024)
                        .plannedAmount(new BigDecimal("4420000.00"))
                        .actualAmount(new BigDecimal("4105000.00"))
                        .build(),
                DashboardStatsDto.BudgetTrend.builder()
                        .year(2025)
                        .plannedAmount(new BigDecimal("4850000.00"))
                        .actualAmount(new BigDecimal("3308700.00"))
                        .build());
    }

    private List<DashboardStatsDto.PerformanceTrend> fakePerformanceTrends() {
        return List.of(
                DashboardStatsDto.PerformanceTrend.builder()
                        .year(2022).averageGrade(13.4).benchmark(12.8).successRate(84.1).build(),
                DashboardStatsDto.PerformanceTrend.builder()
                        .year(2023).averageGrade(13.9).benchmark(13.1).successRate(85.7).build(),
                DashboardStatsDto.PerformanceTrend.builder()
                        .year(2024).averageGrade(14.3).benchmark(13.4).successRate(87.0).build(),
                DashboardStatsDto.PerformanceTrend.builder()
                        .year(2025).averageGrade(14.7).benchmark(13.6).successRate(88.3).build());
    }

    private List<DashboardStatsDto.KpiTarget> fakeKpiTargets() {
        return List.of(
                DashboardStatsDto.KpiTarget.builder()
                        .name("Taux de présence enseignants").unit("%")
                        .currentValue(93.4).targetValue(95.0).build(),
                DashboardStatsDto.KpiTarget.builder()
                        .name("Taux de réussite global").unit("%")
                        .currentValue(88.3).targetValue(90.0).build(),
                DashboardStatsDto.KpiTarget.builder()
                        .name("Satisfaction étudiante").unit("%")
                        .currentValue(86.0).targetValue(90.0).build(),
                DashboardStatsDto.KpiTarget.builder()
                        .name("Taux d'occupation des salles").unit("%")
                        .currentValue(72.5).targetValue(80.0).build(),
                DashboardStatsDto.KpiTarget.builder()
                        .name("Délai moyen de traitement des inscriptions").unit("jours")
                        .currentValue(3.2).targetValue(2.0).build());
    }

    private List<DashboardStatsDto.EnrollmentAction> fakePendingEnrollmentActions() {
        return List.of(
                DashboardStatsDto.EnrollmentAction.builder()
                        .enrollmentId(9821L).status("PRE_ENROLLED").schoolYear("2025-2026")
                        .registrationDate(LocalDate.now().minusDays(1)).build(),
                DashboardStatsDto.EnrollmentAction.builder()
                        .enrollmentId(9818L).status("PARTIALLY_PAID").schoolYear("2025-2026")
                        .registrationDate(LocalDate.now().minusDays(2)).build(),
                DashboardStatsDto.EnrollmentAction.builder()
                        .enrollmentId(9812L).status("WAITING_LIST").schoolYear("2025-2026")
                        .registrationDate(LocalDate.now().minusDays(3)).build(),
                DashboardStatsDto.EnrollmentAction.builder()
                        .enrollmentId(9805L).status("PROMISE").schoolYear("2025-2026")
                        .registrationDate(LocalDate.now().minusDays(4)).build(),
                DashboardStatsDto.EnrollmentAction.builder()
                        .enrollmentId(9799L).status("PRE_ENROLLED").schoolYear("2025-2026")
                        .registrationDate(LocalDate.now().minusDays(5)).build(),
                DashboardStatsDto.EnrollmentAction.builder()
                        .enrollmentId(9791L).status("PARTIALLY_PAID").schoolYear("2025-2026")
                        .registrationDate(LocalDate.now().minusDays(6)).build());
    }

    private List<DashboardStatsDto.RecentActivity> fakeRecentActivities() {
        return List.of(
                DashboardStatsDto.RecentActivity.builder()
                        .actor("admin@edyra.eu").action("SENT")
                        .description("Convocation aux journées portes ouvertes")
                        .occurredAt(LocalDateTime.now().minusHours(2)).successful(true).build(),
                DashboardStatsDto.RecentActivity.builder()
                        .actor("scolarite@edyra.eu").action("SENT")
                        .description("Rappel de paiement — promotion B3")
                        .occurredAt(LocalDateTime.now().minusHours(6)).successful(true).build(),
                DashboardStatsDto.RecentActivity.builder()
                        .actor("direction@edyra.eu").action("SENT")
                        .description("Publication du calendrier des examens")
                        .occurredAt(LocalDateTime.now().minusDays(1)).successful(true).build(),
                DashboardStatsDto.RecentActivity.builder()
                        .actor("rh@edyra.eu").action("SENT")
                        .description("Mise à jour des plannings enseignants")
                        .occurredAt(LocalDateTime.now().minusDays(2)).successful(true).build(),
                DashboardStatsDto.RecentActivity.builder()
                        .actor("admin@edyra.eu").action("SENT")
                        .description("Enquête de satisfaction semestre 1")
                        .occurredAt(LocalDateTime.now().minusDays(3)).successful(true).build(),
                DashboardStatsDto.RecentActivity.builder()
                        .actor("scolarite@edyra.eu").action("SENT")
                        .description("Accusé de réception des dossiers d'inscription")
                        .occurredAt(LocalDateTime.now().minusDays(4)).successful(true).build());
    }
}