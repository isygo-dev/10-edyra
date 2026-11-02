package eu.isygoit.service.mock;

import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.data.*;
import eu.isygoit.enums.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Profile("test")
@RequiredArgsConstructor
public class DashboardStatsMockService implements DashboardStatsServiceApi {

    // Mock city centroids keep exact student addresses out of third-party map requests.
    private static final Map<String, Coordinates> CITY_COORDINATES = Map.of(
            "Bordeaux", new Coordinates(44.8378, -0.5792),
            "Mérignac", new Coordinates(44.8430, -0.6450),
            "Pessac", new Coordinates(44.8060, -0.6320),
            "Talence", new Coordinates(44.8040, -0.5910),
            "Bègles", new Coordinates(44.8070, -0.5500),
            "Le Bouscat", new Coordinates(44.8660, -0.5980));

    private final MockStore store;

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<ExecutiveOverviewStatsDto>> getExecutiveOverview() {
        ExecutiveOverviewStatsDto data = ExecutiveOverviewStatsDto.builder()
                .totalStudents(store.getStudents().stream()
                        .filter(s -> s.getStatus() == IEnumStudentStatus.Types.ACTIVE).count())
                .totalTeachers(store.getTeachers().stream()
                        .filter(t -> t.getStatus() == IEnumTeacherStatus.Types.ACTIVE).count())
                .totalClasses(store.getSchoolClasses().stream()
                        .filter(c -> c.getStatus() == IEnumClassStatus.Types.ACTIVE
                                && c.getCode() != null && !c.getCode().endsWith("-2027"))
                        .count())
                .activeIncidents(store.getIncidents().stream()
                        .filter(i -> i.getStatus() == IEnumIncidentStatus.Types.REPORTED
                                || i.getStatus() == IEnumIncidentStatus.Types.INVESTIGATING)
                        .count())
                .pendingTasks(store.getEnrollments().stream()
                        .filter(e -> isPending(e.getStatus())).count())
                .attendanceRate(getAttendanceRate())
                .build();
        return response(data, null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentStatsDto>> getEnrollmentStats(
            LocalDate from, LocalDate to) {
        Stream<EnrollmentDto> enrollments = store.getEnrollments().stream()
                .filter(e -> e.getRegistrationDate() != null)
                .filter(e -> from == null || !e.getRegistrationDate().isBefore(from))
                .filter(e -> to == null || !e.getRegistrationDate().isAfter(to));
        List<EnrollmentDto> matchingEnrollments = enrollments.toList();

        long confirmed = matchingEnrollments.stream()
                .filter(e -> e.getStatus() == IEnumEnrollmentStatus.Types.CONFIRMED
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PAID
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PARTIALLY_PAID)
                .count();
        double yield = matchingEnrollments.isEmpty() ? 0.0
                : (double) confirmed / matchingEnrollments.size();

        Map<String, Long> statusCounts = matchingEnrollments.stream()
                .filter(e -> e.getStatus() != null)
                .collect(Collectors.groupingBy(e -> e.getStatus().name(), TreeMap::new, Collectors.counting()));
        Map<String, Long> levelCounts = matchingEnrollments.stream()
                .flatMap(enrollment -> store.getStudents().stream()
                        .filter(student -> enrollment.getStudent() != null
                                && enrollment.getStudent().equals(student.getCode()))
                        .flatMap(student -> student.getClasses() == null
                                ? Stream.empty() : student.getClasses().stream())
                        .filter(schoolClass -> schoolClass != null)
                        .map(SchoolClassDto::getSchoolLevelRef)
                        .filter(level -> level != null && level.getName() != null)
                        .map(SchoolLevelDto::getName)
                        .limit(1))
                .collect(Collectors.groupingBy(level -> level, TreeMap::new, Collectors.counting()));

        EnrollmentStatsDto data = EnrollmentStatsDto.builder()
                .yield(yield)
                .retentionRate(0.0)
                .statusBreakdown(statusCounts.entrySet().stream()
                        .map(entry -> new EnrollmentStatsDto.StatusCount(entry.getKey(), entry.getValue()))
                        .toList())
                .enrollmentByLevel(levelCounts.entrySet().stream()
                        .map(entry -> new EnrollmentStatsDto.LevelCount(entry.getKey(), entry.getValue()))
                        .toList())
                .build();
        return response(data, period(from, to));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<AcademicStatsDto>> getAcademicStats() {
        AcademicStatsDto data = AcademicStatsDto.builder()
                .averageGrade(null)
                .successRate(null)
                .totalSubjects(store.getSubjects().size())
                .totalRooms(store.getRooms().size())
                .activeTimetables(store.getTimetables().stream()
                        .filter(t -> t.getStatus() == IEnumTimetableStatus.Types.ACTIVE).count())
                .build();
        return response(data, null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<FinanceStatsDto>> getFinanceStats(
            LocalDate from, LocalDate to) {
        BigDecimal revenue = store.getEnrollments().stream()
                .flatMap(enrollment -> enrollment.getPayments() == null
                        ? Stream.empty() : enrollment.getPayments().stream())
                .filter(payment -> payment.getPaymentDate() != null)
                .filter(payment -> from == null || !payment.getPaymentDate().isBefore(from))
                .filter(payment -> to == null || !payment.getPaymentDate().isAfter(to))
                .map(payment -> payment.getAmount() == null
                        ? BigDecimal.ZERO : BigDecimal.valueOf(payment.getAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<BudgetDto> activeBudgets = store.getBudgets().stream()
                .filter(budget -> budget.getStatus() == IEnumBudgetStatus.Types.ACTIVE)
                .toList();
        BigDecimal planned = sumBudgets(activeBudgets, BudgetMinDto::getPlannedAmount);
        BigDecimal actual = sumBudgets(activeBudgets, BudgetMinDto::getActualAmount);
        double usedPercentage = planned.signum() == 0 ? 0.0
                : actual.multiply(BigDecimal.valueOf(100))
                .divide(planned, 2, RoundingMode.HALF_UP).doubleValue();
        List<FinanceStatsDto.BudgetTrend> trends = store.getBudgets().stream()
                .filter(budget -> budget.getBudgetYear() != null)
                .collect(Collectors.groupingBy(BudgetMinDto::getBudgetYear, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> FinanceStatsDto.BudgetTrend.builder()
                        .year(entry.getKey())
                        .plannedAmount(sumBudgets(entry.getValue(), BudgetMinDto::getPlannedAmount))
                        .actualAmount(sumBudgets(entry.getValue(), BudgetMinDto::getActualAmount))
                        .build())
                .toList();

        FinanceStatsDto data = FinanceStatsDto.builder()
                .totalRevenue(revenue)
                .plannedBudget(planned)
                .actualBudget(actual)
                .budgetUsedPercentage(usedPercentage)
                .budgetTrends(trends)
                .build();
        return response(data, period(from, to));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffStatsDto>> getStaffStats() {
        List<StaffDto> activeStaff = store.getStaff().stream()
                .filter(staff -> staff.getStatus() == IEnumStaffStatus.Types.ACTIVE)
                .toList();
        Map<String, List<StaffDto>> staffByDepartment = activeStaff.stream()
                .filter(staff -> staff.getDepartment() != null && !staff.getDepartment().isBlank())
                .collect(Collectors.groupingBy(StaffDto::getDepartment, TreeMap::new, Collectors.toList()));
        List<StaffStatsDto.DepartmentWorkload> workload = staffByDepartment.entrySet().stream()
                .map(entry -> StaffStatsDto.DepartmentWorkload.builder()
                        .department(entry.getKey())
                        .averageHoursPerWeek(entry.getValue().stream()
                                .map(StaffDto::getWeeklyHours)
                                .filter(hours -> hours != null)
                                .mapToDouble(Double::doubleValue)
                                .average().orElse(0.0))
                        .build())
                .toList();

        StaffStatsDto data = StaffStatsDto.builder()
                .totalStaff(activeStaff.size())
                .totalTeachers(store.getTeachers().stream()
                        .filter(teacher -> teacher.getStatus() == IEnumTeacherStatus.Types.ACTIVE).count())
                .workloadByDepartment(workload)
                .build();
        return response(data, null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<OperationsStatsDto>> getOperationsStats() {
        List<ProjectDto> activeProjects = store.getProjects().stream()
                .filter(project -> project.getStatus() == IEnumProjectStatus.Types.IN_PROGRESS)
                .toList();
        List<OperationsStatsDto.RecentActivity> activities = store.getMessages().stream()
                .filter(message -> IEnumMessageStatus.Types.SENT.name().equals(message.getStatus()))
                .sorted(Comparator.comparing(MessageDto::getSendDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(6)
                .map(message -> OperationsStatsDto.RecentActivity.builder()
                        .actor(message.getSender())
                        .action(IEnumMessageStatus.Types.SENT.name())
                        .description(message.getTitle())
                        .occurredAt(message.getSendDate())
                        .build())
                .toList();
        OperationsStatsDto data = OperationsStatsDto.builder()
                .roomUtilizationRate(0.0)
                .activeProjects(activeProjects.size())
                .averageProjectProgress(activeProjects.stream()
                        .map(ProjectDto::getProgress)
                        .filter(progress -> progress != null)
                        .mapToInt(Integer::intValue)
                        .average().orElse(0.0))
                .recentActivities(activities)
                .build();
        return response(data, null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StudentGeographicStatsDto>> getStudentGeographicStats() {
        List<StudentGeographicStatsDto.LocationCount> locations = store.getStudents().stream()
                .filter(student -> student.getStatus() == IEnumStudentStatus.Types.ACTIVE)
                .filter(student -> student.getCity() != null && !student.getCity().isBlank())
                .collect(Collectors.groupingBy(student -> new LocationKey(
                                student.getCity().trim(),
                                student.getPostalCode() == null ? "" : student.getPostalCode().trim(),
                                student.getCountry() == null ? "" : student.getCountry().trim()),
                        Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Coordinates coordinates = CITY_COORDINATES.get(entry.getKey().city());
                    return StudentGeographicStatsDto.LocationCount.builder()
                            .city(entry.getKey().city())
                            .postalCode(entry.getKey().postalCode())
                            .country(entry.getKey().country())
                            .latitude(coordinates == null ? null : coordinates.latitude())
                            .longitude(coordinates == null ? null : coordinates.longitude())
                            .count(entry.getValue())
                            .build();
                })
                .sorted(Comparator.comparingLong(StudentGeographicStatsDto.LocationCount::getCount).reversed()
                        .thenComparing(StudentGeographicStatsDto.LocationCount::getCity))
                .toList();
        return response(StudentGeographicStatsDto.builder().locationBreakdown(locations).build(), null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<TeacherGeographicStatsDto>> getTeacherGeographicStats() {
        List<TeacherGeographicStatsDto.LocationCount> locations = store.getTeachers().stream()
                .filter(teacher -> teacher.getStatus() == IEnumTeacherStatus.Types.ACTIVE)
                .filter(teacher -> teacher.getStaffRef() != null)
                .filter(teacher -> teacher.getStaffRef().getCity() != null
                        && !teacher.getStaffRef().getCity().isBlank())
                .collect(Collectors.groupingBy(teacher -> new LocationKey(
                                teacher.getStaffRef().getCity().trim(),
                                teacher.getStaffRef().getPostalCode() == null
                                        ? "" : teacher.getStaffRef().getPostalCode().trim(),
                                teacher.getStaffRef().getCountry() == null
                                        ? "" : teacher.getStaffRef().getCountry().trim()),
                        Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Coordinates coordinates = CITY_COORDINATES.get(entry.getKey().city());
                    return TeacherGeographicStatsDto.LocationCount.builder()
                            .city(entry.getKey().city())
                            .postalCode(entry.getKey().postalCode())
                            .country(entry.getKey().country())
                            .latitude(coordinates == null ? null : coordinates.latitude())
                            .longitude(coordinates == null ? null : coordinates.longitude())
                            .count(entry.getValue())
                            .build();
                })
                .sorted(Comparator.comparingLong(TeacherGeographicStatsDto.LocationCount::getCount).reversed()
                        .thenComparing(TeacherGeographicStatsDto.LocationCount::getCity))
                .toList();
        return response(TeacherGeographicStatsDto.builder().locationBreakdown(locations).build(), null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffGeographicStatsDto>> getStaffGeographicStats() {
        List<StaffGeographicStatsDto.LocationCount> locations = store.getStaff().stream()
                .filter(staff -> staff.getStatus() == IEnumStaffStatus.Types.ACTIVE)
                .filter(staff -> staff.getRole() != IEnumStaffRole.Types.TEACHER)
                .filter(staff -> staff.getCity() != null && !staff.getCity().isBlank())
                .collect(Collectors.groupingBy(staff -> new LocationKey(
                                staff.getCity().trim(),
                                staff.getPostalCode() == null ? "" : staff.getPostalCode().trim(),
                                staff.getCountry() == null ? "" : staff.getCountry().trim()),
                        Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Coordinates coordinates = CITY_COORDINATES.get(entry.getKey().city());
                    return StaffGeographicStatsDto.LocationCount.builder()
                            .city(entry.getKey().city())
                            .postalCode(entry.getKey().postalCode())
                            .country(entry.getKey().country())
                            .latitude(coordinates == null ? null : coordinates.latitude())
                            .longitude(coordinates == null ? null : coordinates.longitude())
                            .count(entry.getValue())
                            .build();
                })
                .sorted(Comparator.comparingLong(StaffGeographicStatsDto.LocationCount::getCount).reversed()
                        .thenComparing(StaffGeographicStatsDto.LocationCount::getCity))
                .toList();
        return response(StaffGeographicStatsDto.builder().locationBreakdown(locations).build(), null);
    }

    private double getAttendanceRate() {
        return store.getKpis().stream()
                .filter(kpi -> "Taux de présence enseignants".equals(kpi.getName()))
                .mapToDouble(kpi -> kpi.getCurrentValue() == null ? 0.0 : kpi.getCurrentValue())
                .findFirst().orElse(0.0);
    }

    private boolean isPending(IEnumEnrollmentStatus.Types status) {
        return status == IEnumEnrollmentStatus.Types.PRE_ENROLLED
                || status == IEnumEnrollmentStatus.Types.PROMISE
                || status == IEnumEnrollmentStatus.Types.WAITING_LIST
                || status == IEnumEnrollmentStatus.Types.PARTIALLY_PAID;
    }

    private BigDecimal sumBudgets(List<? extends BudgetMinDto> budgets,
                                  java.util.function.Function<? super BudgetMinDto, BigDecimal> amount) {
        return budgets.stream()
                .map(amount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String period(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return null;
        }
        return (from == null ? "" : from.toString()) + " to " + (to == null ? "" : to.toString());
    }

    private <T> ResponseEntity<DashboardResponseEnvelopeDto<T>> response(T data, String period) {
        DashboardResponseEnvelopeDto<T> envelope = DashboardResponseEnvelopeDto.<T>builder()
                .period(period == null ? "Current" : period)
                .generatedAt(LocalDateTime.now())
                .data(data)
                .warnings(List.of())
                .build();
        return ResponseEntity.ok(envelope);
    }

    private record LocationKey(String city, String postalCode, String country) {
    }

    private record Coordinates(double latitude, double longitude) {
    }
}
