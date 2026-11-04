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
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Profile("test")
@RequiredArgsConstructor
public class DashboardStatsMockService implements DashboardStatsServiceApi {

    private static final int NEAR_CAPACITY_THRESHOLD_PERCENT = 90;
    private static final String CURRENCY = "EUR";
    private static final Set<IEnumEnrollmentStatus.Types> COMMITTED_ENROLLMENT_STATUSES = Set.of(
            IEnumEnrollmentStatus.Types.CONFIRMED,
            IEnumEnrollmentStatus.Types.PARTIALLY_PAID,
            IEnumEnrollmentStatus.Types.PAID);
    private static final Set<IEnumEnrollmentStatus.Types> CAPACITY_PENDING_STATUSES = Set.of(
            IEnumEnrollmentStatus.Types.PROMISE,
            IEnumEnrollmentStatus.Types.PRE_ENROLLED,
            IEnumEnrollmentStatus.Types.WAITING_LIST);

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
                        .filter(c -> c.getStatus() == IEnumClassStatus.Types.ACTIVE)
                        .count())
                .activeIncidents(store.getIncidents().stream()
                        .filter(i -> i.getStatus() == IEnumIncidentStatus.Types.REPORTED
                                || i.getStatus() == IEnumIncidentStatus.Types.INVESTIGATING)
                        .count())
                .pendingTasks(store.getEnrollments().stream()
                        .filter(e -> isTaskPending(e.getStatus())).count())
                .attendanceRate(getAttendanceRate())
                .build();
        return response(data, null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentStatsDto>> getEnrollmentStats(
            LocalDate from, LocalDate to) {
        LocalDate start = from == null ? LocalDate.now().withDayOfYear(1) : from;
        LocalDate end = to == null ? LocalDate.now() : to;
        if (start.isAfter(end)) {
            return ResponseEntity.badRequest().build();
        }
        Stream<EnrollmentDto> enrollments = store.getEnrollments().stream()
                .filter(e -> e.getRegistrationDate() != null)
                .filter(e -> !e.getRegistrationDate().isBefore(start))
                .filter(e -> !e.getRegistrationDate().isAfter(end));
        List<EnrollmentDto> matchingEnrollments = enrollments.toList();

        long confirmed = matchingEnrollments.stream()
                .filter(e -> e.getStatus() == IEnumEnrollmentStatus.Types.CONFIRMED
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PAID
                        || e.getStatus() == IEnumEnrollmentStatus.Types.PARTIALLY_PAID)
                .count();
        Double yield = matchingEnrollments.isEmpty() ? null
                : (double) confirmed / matchingEnrollments.size();
        LocalDate previousStart = start.minusYears(1);
        LocalDate previousEnd = end.minusYears(1);
        List<EnrollmentDto> previousEnrollments = store.getEnrollments().stream()
                .filter(e -> e.getRegistrationDate() != null)
                .filter(e -> !e.getRegistrationDate().isBefore(previousStart))
                .filter(e -> !e.getRegistrationDate().isAfter(previousEnd))
                .toList();
        long previousConfirmed = previousEnrollments.stream()
                .filter(e -> e.getStatus() != null && COMMITTED_ENROLLMENT_STATUSES.contains(e.getStatus()))
                .count();
        Double previousYield = previousEnrollments.isEmpty() ? null
                : (double) previousConfirmed / previousEnrollments.size();

        Map<String, Long> statusCounts = matchingEnrollments.stream()
                .filter(e -> e.getStatus() != null)
                .collect(Collectors.groupingBy(e -> e.getStatus().name(), TreeMap::new, Collectors.counting()));
        Map<String, Long> levelCounts = matchingEnrollments.stream()
                .flatMap(enrollment -> enrollment.getAssignments() == null ? Stream.empty()
                        : enrollment.getAssignments().stream()
                                .filter(assignment -> assignment != null && assignment.getSchoolClass() != null)
                                .flatMap(assignment -> store.getSchoolClasses().stream()
                                        .filter(schoolClass -> assignment.getSchoolClass()
                                                .equals(schoolClass.getCode()))
                                        .map(SchoolClassDto::getSchoolLevelRef)
                                        .filter(Objects::nonNull)
                                        .map(SchoolLevelDto::getName)
                                        .filter(Objects::nonNull))
                                .distinct())
                .collect(Collectors.groupingBy(level -> level, TreeMap::new, Collectors.counting()));

        EnrollmentStatsDto data = EnrollmentStatsDto.builder()
                .yield(yield)
                .retentionRate(null)
                .totalApplications(matchingEnrollments.size())
                .confirmedEnrollments(confirmed)
                .periodStart(start)
                .periodEnd(end)
                .previousPeriodStart(previousStart)
                .previousPeriodEnd(previousEnd)
                .previousPeriodYield(previousYield)
                .yieldChangePoints(yield == null || previousYield == null
                        ? null : (yield - previousYield) * 100.0)
                .statusBreakdown(statusCounts.entrySet().stream()
                        .map(entry -> new EnrollmentStatsDto.StatusCount(entry.getKey(), entry.getValue()))
                        .toList())
                .enrollmentByLevel(levelCounts.entrySet().stream()
                        .map(entry -> new EnrollmentStatsDto.LevelCount(entry.getKey(), entry.getValue()))
                        .toList())
                .build();
        return response(data, period(start, end));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<EnrollmentCapacityReportDto>> getEnrollmentCapacity(
            String schoolYear) {
        if (schoolYear == null || schoolYear.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Map<String, CapacityClass> classes = store.getSchoolClasses().stream()
                .filter(schoolClass -> Objects.equals(schoolYear, schoolClass.getSchoolYear()))
                .filter(schoolClass -> schoolClass.getStatus() == IEnumClassStatus.Types.ACTIVE)
                .filter(schoolClass -> schoolClass.getCode() != null)
                .collect(Collectors.toMap(SchoolClassDto::getCode, schoolClass -> new CapacityClass(schoolClass),
                        (first, ignored) -> first, LinkedHashMap::new));
        Map<String, CapacityLevel> levels = new LinkedHashMap<>();
        for (CapacityClass schoolClass : classes.values()) {
            String levelCode = schoolClass.dto.getSchoolLevel();
            if (levelCode != null && !levelCode.isBlank()) {
                levels.computeIfAbsent(levelCode, ignored -> new CapacityLevel(
                        levelCode,
                        schoolClass.dto.getSchoolLevelRef() == null
                                ? null : schoolClass.dto.getSchoolLevelRef().getName(),
                        schoolClass.dto.getSchoolLevelRef() == null
                                ? null : positiveCapacity(schoolClass.dto.getSchoolLevelRef().getCapacity())));
            }
        }

        long unassignedPending = 0;
        for (EnrollmentDto enrollment : store.getEnrollments()) {
            if (!Objects.equals(schoolYear, enrollment.getSchoolYear())) {
                continue;
            }
            Set<String> assignedClasses = enrollment.getAssignments() == null ? Set.of()
                    : enrollment.getAssignments().stream()
                            .filter(Objects::nonNull)
                            .filter(assignment -> assignment.getEndDate() == null)
                            .map(AssignmentDto::getSchoolClass)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());
            for (String code : assignedClasses) {
                CapacityClass schoolClass = classes.get(code);
                if (schoolClass != null && enrollment.getStatus() != null) {
                    schoolClass.add(enrollment.getStatus(), enrollment.getIsRepeating());
                }
            }
            if (enrollment.getStatus() != null && CAPACITY_PENDING_STATUSES.contains(enrollment.getStatus())
                    && assignedClasses.isEmpty()) {
                unassignedPending++;
            }
        }

        for (CapacityClass schoolClass : classes.values()) {
            CapacityLevel level = levels.get(schoolClass.dto.getSchoolLevel());
            if (level != null) {
                level.add(schoolClass);
            }
        }

        EnrollmentCapacityReportDto data = EnrollmentCapacityReportDto.builder()
                .schoolYear(schoolYear)
                .nearCapacityThresholdPercent(NEAR_CAPACITY_THRESHOLD_PERCENT)
                .unassignedPendingCount(unassignedPending)
                .classes(classes.values().stream().map(CapacityClass::toDto).toList())
                .levels(levels.values().stream().map(CapacityLevel::toDto).toList())
                .build();
        return response(data, schoolYear);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<AcademicStatsDto>> getAcademicStats() {
        AcademicStatsDto data = AcademicStatsDto.builder()
                .averageGrade(null)
                .successRate(null)
                .activeEnrollments(store.getEnrollments().stream()
                        .filter(enrollment -> enrollment.getStatus() != null
                                && COMMITTED_ENROLLMENT_STATUSES.contains(enrollment.getStatus()))
                        .count())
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
        LocalDate start = from == null ? LocalDate.now().withDayOfYear(1) : from;
        LocalDate end = to == null ? LocalDate.now() : to;
        if (start.isAfter(end)) {
            return ResponseEntity.badRequest().build();
        }
        List<PaymentDto> payments = store.getEnrollments().stream()
                .flatMap(enrollment -> enrollment.getPayments() == null
                        ? Stream.empty() : enrollment.getPayments().stream())
                .filter(payment -> within(payment.getPaymentDate(), start, end))
                .toList();
        BigDecimal revenue = sumPayments(payments);

        LocalDate previousStart = start.minusYears(1);
        LocalDate previousEnd = end.minusYears(1);
        List<PaymentDto> previousPayments = store.getEnrollments().stream()
                .flatMap(enrollment -> enrollment.getPayments() == null
                        ? Stream.empty() : enrollment.getPayments().stream())
                .filter(payment -> within(payment.getPaymentDate(), previousStart, previousEnd))
                .toList();
        BigDecimal previousRevenue = sumPayments(previousPayments);
        Double revenueChange = revenue == null || previousRevenue == null || previousRevenue.signum() == 0 ? null
                : revenue.subtract(previousRevenue).multiply(BigDecimal.valueOf(100))
                        .divide(previousRevenue, 2, RoundingMode.HALF_UP).doubleValue();

        List<BudgetDto> budgets = store.getBudgets();
        BigDecimal planned = sumBudgets(budgets, BudgetMinDto::getPlannedAmount);
        BigDecimal actual = sumBudgets(budgets, BudgetMinDto::getActualAmount);
        Double usedPercentage = planned.signum() <= 0 ? null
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
                .previousPeriodRevenue(previousRevenue)
                .revenueChangePercentage(revenueChange)
                .periodStart(start)
                .periodEnd(end)
                .previousPeriodStart(previousStart)
                .previousPeriodEnd(previousEnd)
                .plannedBudget(planned)
                .actualBudget(actual)
                .budgetUsedPercentage(usedPercentage)
                .budgetTrends(trends)
                .build();
        return response(data, period(start, end));
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<FinanceComparisonDto>> getFinanceComparison(
            Integer budgetYear, LocalDate from, LocalDate to) {
        if (budgetYear == null || budgetYear < 1 || from == null || to == null || from.isAfter(to)) {
            return ResponseEntity.badRequest().build();
        }

        List<BudgetDto> approvedBudgets = store.getBudgets().stream()
                // Mock budgets have no approval timestamp; ACTIVE is the approved-state equivalent.
                .filter(budget -> budget.getStatus() == IEnumBudgetStatus.Types.ACTIVE)
                .filter(budget -> Objects.equals(budgetYear, budget.getBudgetYear()))
                .filter(budget -> CURRENCY.equals(budget.getCurrency()))
                .filter(budget -> budget.getStartDate() != null && !budget.getStartDate().isAfter(from))
                .filter(budget -> budget.getEndDate() != null && !budget.getEndDate().isBefore(to))
                .toList();
        List<BudgetLineItemDto> lineItems = approvedBudgets.stream()
                .flatMap(budget -> budget.getLineItems() == null
                        ? Stream.empty() : budget.getLineItems().stream())
                .filter(line -> line != null
                        && (line.getCurrency() == null || CURRENCY.equals(line.getCurrency())))
                .toList();

        List<BudgetLineItemDto> plannedExpenses = lineItems.stream()
                .filter(line -> line.getType() == IEnumLineType.Types.EXPENSE)
                .filter(line -> within(line.getDueDate(), from, to))
                .toList();
        List<BudgetLineItemDto> actualExpenses = lineItems.stream()
                .filter(line -> line.getType() == IEnumLineType.Types.EXPENSE)
                .filter(line -> within(line.getPaymentDate() == null
                        ? line.getIncurredDate() : line.getPaymentDate(), from, to))
                .toList();
        List<BudgetLineItemDto> plannedRevenue = lineItems.stream()
                .filter(line -> line.getType() == IEnumLineType.Types.REVENUE)
                .filter(line -> within(line.getDueDate(), from, to))
                .toList();
        long lineItemCount = lineItems.stream()
                .filter(line -> within(line.getDueDate(), from, to)
                        || within(line.getPaymentDate() == null
                                ? line.getIncurredDate() : line.getPaymentDate(), from, to))
                .count();

        List<PaymentDto> payments = store.getEnrollments().stream()
                .flatMap(enrollment -> enrollment.getPayments() == null
                        ? Stream.empty() : enrollment.getPayments().stream())
                .filter(payment -> within(payment.getPaymentDate(), from, to))
                .toList();
        long paymentCount = payments.size();
        BigDecimal receivedRevenue = sumPayments(payments);

        BigDecimal approvedAnnualBudget = approvedBudgets.isEmpty() ? null
                : sumBudgets(approvedBudgets, BudgetMinDto::getPlannedAmount);
        BigDecimal plannedExpenseAmount = approvedBudgets.isEmpty() ? null
                : amountForCount(plannedExpenses, BudgetLineItemMinDto::getPlannedAmount);
        BigDecimal actualExpenseAmount = approvedBudgets.isEmpty() ? null
                : amountForCount(actualExpenses, BudgetLineItemMinDto::getActualAmount);
        BigDecimal plannedRevenueAmount = approvedBudgets.isEmpty() ? null
                : amountForCount(plannedRevenue, BudgetLineItemMinDto::getPlannedAmount);
        BigDecimal expenseVariance = variance(actualExpenseAmount, plannedExpenseAmount);
        BigDecimal revenueVariance = variance(receivedRevenue, plannedRevenueAmount);

        FinanceComparisonDto data = FinanceComparisonDto.builder()
                .budgetYear(budgetYear)
                .periodStart(from)
                .periodEnd(to)
                .currency(CURRENCY)
                .organizationalScope("mock")
                .approvedAnnualBudget(approvedAnnualBudget)
                .plannedExpenses(plannedExpenseAmount)
                .actualExpenses(actualExpenseAmount)
                .expenseVariance(expenseVariance)
                .expenseVariancePercentage(variancePercentage(expenseVariance, plannedExpenseAmount))
                .plannedRevenue(plannedRevenueAmount)
                .receivedRevenue(paymentCount == 0 ? BigDecimal.ZERO : receivedRevenue)
                .revenueVariance(revenueVariance)
                .revenueVariancePercentage(variancePercentage(revenueVariance, plannedRevenueAmount))
                .approvedBudgetCount((long) approvedBudgets.size())
                .budgetLineItemCount(lineItemCount)
                .paymentCount(paymentCount)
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
    public ResponseEntity<DashboardResponseEnvelopeDto<OperationsStatsDto>> getOperationsStats(
            int page, int size) {
        if (page < 0 || size < 1 || size > OperationsStatsDto.MAX_RECENT_ACTIVITIES_PAGE_SIZE) {
            throw new IllegalArgumentException("Invalid recent activities page request");
        }
        List<ProjectDto> activeProjects = store.getProjects().stream()
                .filter(project -> project.getStatus() == IEnumProjectStatus.Types.IN_PROGRESS)
                .toList();
        List<OperationsStatsDto.RecentActivity> activities = store.getMessages().stream()
                .filter(message -> message.getStatus() == IEnumMessageStatus.Types.SENT)
                .sorted(Comparator.comparing(MessageDto::getSendDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(message -> OperationsStatsDto.RecentActivity.builder()
                        .actor(message.getSender())
                        .action(IEnumMessageStatus.Types.SENT.name())
                        .description(message.getTitle())
                        .occurredAt(message.getSendDate())
                        .build())
                .toList();
        long offset = (long) page * size;
        List<OperationsStatsDto.RecentActivity> pageActivities = offset >= activities.size()
                ? List.of()
                : activities.subList((int) offset,
                        (int) Math.min(offset + size, activities.size()));
        OperationsStatsDto data = OperationsStatsDto.builder()
                .roomUtilizationRate(0.0)
                .activeProjects(activeProjects.size())
                .averageProjectProgress(activeProjects.stream()
                        .map(ProjectDto::getProgress)
                        .filter(progress -> progress != null)
                        .mapToInt(Integer::intValue)
                        .average().orElse(0.0))
                .recentActivities(pageActivities)
                .recentActivitiesPage(page)
                .recentActivitiesTotalPages((int) Math.ceil((double) activities.size() / size))
                .recentActivitiesTotalElements(activities.size())
                .recentActivitiesPageSize(size)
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
                        .thenComparing(StudentGeographicStatsDto.LocationCount::getCity)
                        .thenComparing(StudentGeographicStatsDto.LocationCount::getPostalCode)
                        .thenComparing(StudentGeographicStatsDto.LocationCount::getCountry))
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
                        .thenComparing(TeacherGeographicStatsDto.LocationCount::getCity)
                        .thenComparing(TeacherGeographicStatsDto.LocationCount::getPostalCode)
                        .thenComparing(TeacherGeographicStatsDto.LocationCount::getCountry))
                .toList();
        return response(TeacherGeographicStatsDto.builder().locationBreakdown(locations).build(), null);
    }

    @Override
    public ResponseEntity<DashboardResponseEnvelopeDto<StaffGeographicStatsDto>> getStaffGeographicStats() {
        List<StaffGeographicStatsDto.LocationCount> locations = store.getStaff().stream()
                .filter(staff -> staff.getStatus() == IEnumStaffStatus.Types.ACTIVE)
                .filter(staff -> staff.getRole() != null && staff.getRole() != IEnumStaffRole.Types.TEACHER)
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
                        .thenComparing(StaffGeographicStatsDto.LocationCount::getCity)
                        .thenComparing(StaffGeographicStatsDto.LocationCount::getPostalCode)
                        .thenComparing(StaffGeographicStatsDto.LocationCount::getCountry))
                .toList();
        return response(StaffGeographicStatsDto.builder().locationBreakdown(locations).build(), null);
    }

    private double getAttendanceRate() {
        return store.getKpis().stream()
                .filter(kpi -> "Taux de présence enseignants".equals(kpi.getName()))
                .mapToDouble(kpi -> kpi.getCurrentValue() == null ? 0.0 : kpi.getCurrentValue())
                .findFirst().orElse(0.0);
    }

    private boolean isTaskPending(IEnumEnrollmentStatus.Types status) {
        return status == IEnumEnrollmentStatus.Types.PRE_ENROLLED
                || status == IEnumEnrollmentStatus.Types.PROMISE
                || status == IEnumEnrollmentStatus.Types.WAITING_LIST;
    }

    private BigDecimal sumBudgets(List<? extends BudgetMinDto> budgets,
                                  java.util.function.Function<? super BudgetMinDto, BigDecimal> amount) {
        return budgets.stream()
                .map(amount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumLineItems(List<? extends BudgetLineItemMinDto> lineItems,
                                    java.util.function.Function<? super BudgetLineItemMinDto, BigDecimal> amount) {
        return lineItems.stream()
                .map(amount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private BigDecimal amountForCount(
            List<? extends BudgetLineItemMinDto> lineItems,
            java.util.function.Function<? super BudgetLineItemMinDto, BigDecimal> amount) {
        return lineItems.isEmpty() ? BigDecimal.ZERO : sumLineItems(lineItems, amount);
    }

    private BigDecimal sumPayments(List<PaymentDto> payments) {
        return payments.stream()
                .map(PaymentDto::getAmount)
                .filter(Objects::nonNull)
                .map(BigDecimal::valueOf)
                .reduce(BigDecimal::add)
                .orElse(null);
    }

    private boolean within(LocalDate date, LocalDate from, LocalDate to) {
        return date != null && !date.isBefore(from) && !date.isAfter(to);
    }

    private BigDecimal variance(BigDecimal actual, BigDecimal planned) {
        return actual == null || planned == null ? null : actual.subtract(planned);
    }

    private BigDecimal variancePercentage(BigDecimal variance, BigDecimal planned) {
        return variance == null || planned == null || planned.signum() == 0 ? null
                : variance.multiply(BigDecimal.valueOf(100))
                        .divide(planned, 2, RoundingMode.HALF_UP);
    }

    private Integer positiveCapacity(Integer capacity) {
        return capacity != null && capacity > 0 ? capacity : null;
    }

    private Double occupancy(long count, Integer capacity) {
        return capacity == null ? null : Math.round(count * 10000.0 / capacity) / 100.0;
    }

    private EnrollmentCapacityReportDto.CapacityAlert capacityAlert(
            Integer capacity, long confirmed, long pending) {
        if (capacity == null) {
            return EnrollmentCapacityReportDto.CapacityAlert.UNKNOWN;
        }
        long projected = confirmed + pending;
        if (projected > capacity) {
            return EnrollmentCapacityReportDto.CapacityAlert.OVER_CAPACITY;
        }
        if (projected == capacity) {
            return EnrollmentCapacityReportDto.CapacityAlert.AT_CAPACITY;
        }
        return projected * 100.0 / capacity >= NEAR_CAPACITY_THRESHOLD_PERCENT
                ? EnrollmentCapacityReportDto.CapacityAlert.NEAR_CAPACITY
                : EnrollmentCapacityReportDto.CapacityAlert.NORMAL;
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

    private static final class CapacityCounts {
        private final Map<IEnumEnrollmentStatus.Types, Long> statuses =
                new EnumMap<>(IEnumEnrollmentStatus.Types.class);
        private long confirmed;
        private long pending;
        private long repeating;

        private void add(IEnumEnrollmentStatus.Types status, Boolean isRepeating) {
            statuses.merge(status, 1L, Long::sum);
            if (COMMITTED_ENROLLMENT_STATUSES.contains(status)) {
                confirmed++;
                if (Boolean.TRUE.equals(isRepeating)) {
                    repeating++;
                }
            } else if (CAPACITY_PENDING_STATUSES.contains(status)) {
                pending++;
                if (Boolean.TRUE.equals(isRepeating)) {
                    repeating++;
                }
            }
        }

        private void merge(CapacityCounts other) {
            other.statuses.forEach((status, count) -> statuses.merge(status, count, Long::sum));
            confirmed += other.confirmed;
            pending += other.pending;
            repeating += other.repeating;
        }

        private Map<String, Long> breakdown() {
            Map<String, Long> result = new LinkedHashMap<>();
            for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
                result.put(status.name(), statuses.getOrDefault(status, 0L));
            }
            return result;
        }
    }

    private final class CapacityClass {
        private final SchoolClassDto dto;
        private final Integer capacity;
        private final CapacityCounts counts = new CapacityCounts();

        private CapacityClass(SchoolClassDto dto) {
            this.dto = dto;
            this.capacity = positiveCapacity(dto.getMaxStudents());
        }

        private void add(IEnumEnrollmentStatus.Types status, Boolean repeating) {
            counts.add(status, repeating);
        }

        private EnrollmentCapacityReportDto.ClassCapacity toDto() {
            long projected = counts.confirmed + counts.pending;
            return EnrollmentCapacityReportDto.ClassCapacity.builder()
                    .code(dto.getCode())
                    .name(dto.getName())
                    .schoolLevel(dto.getSchoolLevel())
                    .schoolLevelName(dto.getSchoolLevelRef() == null
                            ? null : dto.getSchoolLevelRef().getName())
                    .capacity(capacity)
                    .capacitySource(capacity == null
                            ? EnrollmentCapacityReportDto.CapacitySource.UNKNOWN
                            : EnrollmentCapacityReportDto.CapacitySource.SCHOOL_CLASS)
                    .confirmedCount(counts.confirmed)
                    .pendingCount(counts.pending)
                    .reEnrolledCount(counts.repeating)
                    .occupancyPercent(occupancy(counts.confirmed, capacity))
                    .projectedOccupancyPercent(occupancy(projected, capacity))
                    .alert(capacityAlert(capacity, counts.confirmed, counts.pending))
                    .enrollmentCountsByStatus(counts.breakdown())
                    .build();
        }
    }

    private final class CapacityLevel {
        private final String code;
        private final String name;
        private final Integer configuredCapacity;
        private final CapacityCounts counts = new CapacityCounts();
        private int classCount;
        private long summedClassCapacity;
        private boolean allClassCapacitiesKnown = true;

        private CapacityLevel(String code, String name, Integer configuredCapacity) {
            this.code = code;
            this.name = name;
            this.configuredCapacity = configuredCapacity;
        }

        private void add(CapacityClass schoolClass) {
            classCount++;
            if (schoolClass.capacity == null) {
                allClassCapacitiesKnown = false;
            } else {
                summedClassCapacity += schoolClass.capacity;
            }
            counts.merge(schoolClass.counts);
        }

        private Integer capacity() {
            if (configuredCapacity != null) {
                return configuredCapacity;
            }
            return classCount > 0 && allClassCapacitiesKnown
                    ? Math.toIntExact(summedClassCapacity) : null;
        }

        private EnrollmentCapacityReportDto.CapacitySource capacitySource() {
            if (configuredCapacity != null) {
                return EnrollmentCapacityReportDto.CapacitySource.SCHOOL_LEVEL;
            }
            return classCount > 0 && allClassCapacitiesKnown
                    ? EnrollmentCapacityReportDto.CapacitySource.SUM_OF_CLASSES
                    : EnrollmentCapacityReportDto.CapacitySource.UNKNOWN;
        }

        private EnrollmentCapacityReportDto.LevelCapacity toDto() {
            Integer capacity = capacity();
            long projected = counts.confirmed + counts.pending;
            return EnrollmentCapacityReportDto.LevelCapacity.builder()
                    .code(code)
                    .name(name)
                    .capacity(capacity)
                    .capacitySource(capacitySource())
                    .confirmedCount(counts.confirmed)
                    .pendingCount(counts.pending)
                    .reEnrolledCount(counts.repeating)
                    .occupancyPercent(occupancy(counts.confirmed, capacity))
                    .projectedOccupancyPercent(occupancy(projected, capacity))
                    .alert(capacityAlert(capacity, counts.confirmed, counts.pending))
                    .enrollmentCountsByStatus(counts.breakdown())
                    .build();
        }
    }
}
