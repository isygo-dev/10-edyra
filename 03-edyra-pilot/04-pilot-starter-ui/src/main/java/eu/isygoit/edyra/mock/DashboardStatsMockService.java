package eu.isygoit.edyra.mock;

import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.dto.data.MessageDto;
import eu.isygoit.dto.data.PerformanceDto;
import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumIncidentStatus;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.enums.IEnumSurveyStatus;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.enums.IEnumTimetableStatus;
import eu.isygoit.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class DashboardStatsMockService implements DashboardService<DashboardStatsDto> {

    // Mock city centroids keep exact student addresses out of third-party map requests.
    private static final Map<String, Coordinates> STUDENT_CITY_COORDINATES = Map.of(
            "Bordeaux", new Coordinates(44.8378, -0.5792),
            "Mérignac", new Coordinates(44.8430, -0.6450),
            "Pessac", new Coordinates(44.8060, -0.6320),
            "Talence", new Coordinates(44.8040, -0.5910),
            "Bègles", new Coordinates(44.8070, -0.5500),
            "Le Bouscat", new Coordinates(44.8660, -0.5980));

    private final MockStore store;

    public DashboardStatsDto getDashboardStats() {
        long totalStudents = store.getStudents().stream()
                .filter(s -> s.getStatus() == IEnumStudentStatus.Types.ACTIVE).count();
        long totalTeachers = store.getTeachers().stream()
                .filter(t -> t.getStatus() == IEnumTeacherStatus.Types.ACTIVE).count();
        long totalClasses = store.getSchoolClasses().stream()
                .filter(c -> c.getStatus() == IEnumClassStatus.Types.ACTIVE
                        && c.getCode() != null && !c.getCode().endsWith("-2027"))
                .count();
        long activeIncidents = store.getIncidents().stream()
                .filter(i -> i.getStatus() == IEnumIncidentStatus.Types.REPORTED
                        || i.getStatus() == IEnumIncidentStatus.Types.INVESTIGATING)
                .count();
        long pendingEnrollments = store.getEnrollments().stream()
                .filter(e -> isPending(e.getStatus()))
                .count();
        long activeEnrollments = store.getEnrollments().stream()
                .filter(e -> e.getStatus() == IEnumEnrollmentStatus.Types.CONFIRMED
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PARTIALLY_PAID
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PAID)
                .count();

        List<BudgetDto> activeBudgets = store.getBudgets().stream()
                .filter(b -> b.getStatus() == IEnumBudgetStatus.Types.ACTIVE)
                .toList();
        BigDecimal plannedBudget = activeBudgets.stream()
                .map(b -> b.getPlannedAmount() == null ? BigDecimal.ZERO : b.getPlannedAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal actualBudget = activeBudgets.stream()
                .map(b -> b.getActualAmount() == null ? BigDecimal.ZERO : b.getActualAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        double budgetUsed = plannedBudget.signum() == 0 ? 0.0
                : actualBudget.multiply(BigDecimal.valueOf(100))
                .divide(plannedBudget, 2, RoundingMode.HALF_UP).doubleValue();

        List<DashboardStatsDto.PerformanceTrend> performanceTrends = store.getPerformances().stream()
                .filter(p -> p.getStudentCount() > 0 && p.getYear() > 0)
                .collect(Collectors.groupingBy(PerformanceDto::getYear, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toPerformanceTrend(entry.getKey(), entry.getValue()))
                .toList();
        DashboardStatsDto.PerformanceTrend latestPerformance = performanceTrends.isEmpty()
                ? null : performanceTrends.get(performanceTrends.size() - 1);
        List<DashboardStatsDto.BudgetTrend> budgetTrends = store.getBudgets().stream()
                .filter(b -> b.getBudgetYear() != null && b.getPlannedAmount() != null
                        && b.getActualAmount() != null && b.getActualAmount().signum() > 0)
                .collect(Collectors.groupingBy(BudgetMinDto::getBudgetYear, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toBudgetTrend(entry.getKey(), entry.getValue()))
                .toList();
        List<DashboardStatsDto.KpiTarget> kpiTargets = store.getKpis().stream()
                .filter(k -> k.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED
                        && k.getCurrentValue() != null && k.getTargetValue() != null)
                .map(this::toKpiTarget)
                .toList();
        List<DashboardStatsDto.EnrollmentStatusCount> enrollmentStatusBreakdown = store.getEnrollments().stream()
                .filter(e -> e.getStatus() != null)
                .collect(Collectors.groupingBy(e -> e.getStatus().name(), TreeMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> DashboardStatsDto.EnrollmentStatusCount.builder()
                        .status(entry.getKey()).count(entry.getValue()).build())
                .toList();
        List<DashboardStatsDto.EnrollmentAction> pendingEnrollmentActions = store.getEnrollments().stream()
                .filter(e -> isPending(e.getStatus()))
                .sorted(Comparator.comparing(EnrollmentDto::getRegistrationDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .map(this::toEnrollmentAction)
                .toList();
        List<DashboardStatsDto.RecentActivity> recentActivities = store.getMessages().stream()
                .filter(m -> IEnumMessageStatus.Types.SENT.name().equals(m.getStatus()))
                .sorted(Comparator.comparing(MessageDto::getSendDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .map(this::toRecentActivity)
                .toList();
        List<DashboardStatsDto.StudentLocationCount> studentLocationBreakdown = store.getStudents().stream()
                .filter(student -> student.getStatus() == IEnumStudentStatus.Types.ACTIVE)
                .filter(student -> student.getCity() != null && !student.getCity().isBlank())
                .collect(Collectors.groupingBy(student -> new StudentLocationKey(
                        student.getCity().trim(),
                        student.getPostalCode() == null ? "" : student.getPostalCode().trim(),
                        student.getCountry() == null ? "" : student.getCountry().trim()),
                        Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Coordinates coordinates = STUDENT_CITY_COORDINATES.get(entry.getKey().city());
                    return DashboardStatsDto.StudentLocationCount.builder()
                            .city(entry.getKey().city())
                            .postalCode(entry.getKey().postalCode())
                            .country(entry.getKey().country())
                            .latitude(coordinates == null ? null : coordinates.latitude())
                            .longitude(coordinates == null ? null : coordinates.longitude())
                            .count(entry.getValue())
                            .build();
                })
                .sorted(Comparator.comparingLong(DashboardStatsDto.StudentLocationCount::getCount).reversed()
                        .thenComparing(DashboardStatsDto.StudentLocationCount::getCity))
                .toList();

        double attendance = store.getKpis().stream()
                .filter(k -> "Taux de présence enseignants".equals(k.getName()))
                .mapToDouble(k -> k.getCurrentValue() == null ? 0.0 : k.getCurrentValue())
                .findFirst().orElse(0.0);
        long compliantItems = store.getCompliances().stream()
                .filter(c -> c.getStatus() == IEnumComplianceStatus.Types.COMPLIANT).count();
        double complianceRate = store.getCompliances().isEmpty() ? 0.0
                : compliantItems * 100.0 / store.getCompliances().size();

        return DashboardStatsDto.builder()
                .totalStudents(totalStudents)
                .totalTeachers(totalTeachers)
                .totalClasses(totalClasses)
                .averageGrade(latestPerformance == null ? 0.0 : latestPerformance.getAverageGrade())
                .averageSuccessRate(latestPerformance == null ? 0.0 : latestPerformance.getSuccessRate())
                .attendanceRate(attendance)
                .pendingTasks(pendingEnrollments)
                .budgetUsedPercentage(budgetUsed)
                .activeIncidents(activeIncidents)
                .activeEnrollments(activeEnrollments)
                .totalSubjects(store.getSubjects().size())
                .activeTimetables(store.getTimetables().stream()
                        .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.ACTIVE).count())
                .totalRooms(store.getRooms().size())
                .totalStaff(store.getStaff().size())
                .totalResources(store.getResources().size())
                .activeProjects(store.getProjects().stream()
                        .filter(p -> p.getStatus() == IEnumProjectStatus.Types.IN_PROGRESS).count())
                .activeKpis(store.getKpis().stream()
                        .filter(k -> k.getStatus() == IEnumEnabledBinaryStatus.Types.ENABLED).count())
                .activeSurveys(store.getSurveys().stream()
                        .filter(s -> s.getStatus() == IEnumSurveyStatus.Types.ACTIVE).count())
                .sentMessages(store.getMessages().stream()
                        .filter(m -> IEnumMessageStatus.Types.SENT.name().equals(m.getStatus())).count())
                .complianceRate(complianceRate)
                .plannedBudget(plannedBudget)
                .actualBudget(actualBudget)
                .performanceTrends(performanceTrends)
                .budgetTrends(budgetTrends)
                .kpiTargets(kpiTargets)
                .enrollmentStatusBreakdown(enrollmentStatusBreakdown)
                .pendingEnrollmentActions(pendingEnrollmentActions)
                .recentActivities(recentActivities)
                .studentLocationBreakdown(studentLocationBreakdown)
                .build();
    }

    private record StudentLocationKey(String city, String postalCode, String country) {
    }

    private record Coordinates(double latitude, double longitude) {
    }

    private DashboardStatsDto.PerformanceTrend toPerformanceTrend(int year, List<PerformanceDto> performances) {
        double studentCount = performances.stream().mapToInt(PerformanceDto::getStudentCount).sum();
        return DashboardStatsDto.PerformanceTrend.builder()
                .year(year)
                .averageGrade(weightedAverage(performances, PerformanceDto::getAverageScore, studentCount))
                .benchmark(weightedAverage(performances, PerformanceDto::getBenchmark, studentCount))
                .successRate(weightedAverage(performances, PerformanceDto::getPassRate, studentCount))
                .build();
    }

    private DashboardStatsDto.BudgetTrend toBudgetTrend(int year, List<? extends BudgetMinDto> budgets) {
        return DashboardStatsDto.BudgetTrend.builder()
                .year(year)
                .plannedAmount(sum(budgets, BudgetMinDto::getPlannedAmount))
                .actualAmount(sum(budgets, BudgetMinDto::getActualAmount))
                .build();
    }

    private BigDecimal sum(List<? extends BudgetMinDto> budgets,
                           java.util.function.Function<? super BudgetMinDto, BigDecimal> amount) {
        return budgets.stream()
                .map(amount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private DashboardStatsDto.KpiTarget toKpiTarget(KpiDto kpi) {
        return DashboardStatsDto.KpiTarget.builder()
                .name(kpi.getName())
                .unit(kpi.getUnit())
                .currentValue(kpi.getCurrentValue())
                .targetValue(kpi.getTargetValue())
                .build();
    }

    private DashboardStatsDto.EnrollmentAction toEnrollmentAction(EnrollmentDto enrollment) {
        return DashboardStatsDto.EnrollmentAction.builder()
                .enrollmentId(enrollment.getId())
                .status(enrollment.getStatus().name())
                .schoolYear(enrollment.getSchoolYear())
                .registrationDate(enrollment.getRegistrationDate())
                .build();
    }

    private DashboardStatsDto.RecentActivity toRecentActivity(MessageDto message) {
        return DashboardStatsDto.RecentActivity.builder()
                .actor(message.getSender())
                .action(IEnumMessageStatus.Types.SENT.name())
                .description(message.getTitle())
                .occurredAt(message.getSendDate())
                .successful(true)
                .build();
    }

    private boolean isPending(IEnumEnrollmentStatus.Types status) {
        return status == IEnumEnrollmentStatus.Types.PRE_ENROLLED
                || status == IEnumEnrollmentStatus.Types.PROMISE
                || status == IEnumEnrollmentStatus.Types.WAITING_LIST
                || status == IEnumEnrollmentStatus.Types.PARTIALLY_PAID;
    }

    private double weightedAverage(List<PerformanceDto> performances,
                                   ToDoubleFunction<PerformanceDto> value,
                                   double studentCount) {
        if (studentCount == 0.0) {
            return 0.0;
        }
        return performances.stream()
                .mapToDouble(p -> value.applyAsDouble(p) * p.getStudentCount())
                .sum() / studentCount;
    }
}