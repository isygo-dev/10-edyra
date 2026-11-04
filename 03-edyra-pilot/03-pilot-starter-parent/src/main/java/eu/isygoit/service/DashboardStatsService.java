package eu.isygoit.service;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.model.Message;
import eu.isygoit.repository.*;
import eu.isygoit.repository.StudentRepository.StudentLocationCountView;
import eu.isygoit.repository.TeacherRepository.TeacherLocationCountView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class DashboardStatsService {

    private static final Set<IEnumEnrollmentStatus.Types> CAPACITY_COMMITTED_STATUSES = Set.of(
            IEnumEnrollmentStatus.Types.CONFIRMED,
            IEnumEnrollmentStatus.Types.PARTIALLY_PAID,
            IEnumEnrollmentStatus.Types.PAID);
    private static final Set<IEnumEnrollmentStatus.Types> CAPACITY_PENDING_STATUSES = Set.of(
            IEnumEnrollmentStatus.Types.PROMISE,
            IEnumEnrollmentStatus.Types.PRE_ENROLLED,
            IEnumEnrollmentStatus.Types.WAITING_LIST);
    @Value("${edyra.pilot.enrollment.capacity.warning-threshold-percent:90}")
    private int nearCapacityThresholdPercent = 90;

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private SchoolClassRepository schoolClassRepository;
    @Autowired
    private IncidentRepository incidentRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private StudentAttendanceRepository studentAttendanceRepository;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private BudgetRepository budgetRepository;
    @Autowired
    private BudgetLineItemRepository budgetLineItemRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private TimeTableSlotRepository timeTableSlotRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private TimeTableRepository timeTableRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private MessageRepository messageRepository;

    @Cacheable(value = "dashboard_executive", key = "#tenant + '_' + T(java.time.LocalDate).now()")
    public ExecutiveOverviewStatsDto getExecutiveOverview(String tenant) {
        LocalDate periodEnd = LocalDate.now();
        LocalDate periodStart = periodEnd.minusDays(29);
        long attendanceRecords = studentAttendanceRepository.countByTenantAndDateRange(tenant, periodStart, periodEnd);
        long attendedRecords = studentAttendanceRepository.countPresentByTenantAndDateRange(tenant, periodStart, periodEnd);
        return ExecutiveOverviewStatsDto.builder()
                .totalStudents(studentRepository.countActiveStudents(tenant))
                .totalTeachers(teacherRepository.countActiveTeachers(tenant))
                .totalClasses(schoolClassRepository.countActiveByTenant(tenant))
                .activeIncidents(incidentRepository.countActiveIncidents(tenant))
                .pendingTasks(calculatePendingTasks(tenant))
                .attendanceRate(attendanceRecords == 0 ? null : rate(attendedRecords, attendanceRecords))
                .attendancePeriodStart(periodStart)
                .attendancePeriodEnd(periodEnd)
                .build();
    }

    public EnrollmentStatsDto getEnrollmentStats(String tenant, LocalDate from, LocalDate to) {
        List<EnrollmentRepository.StatusCountView> statusCounts =
                enrollmentRepository.countByStatusAndRegistrationDate(tenant, from, to);
        EnrollmentSummary summary = summarizeEnrollments(statusCounts);

        LocalDate previousStart = from.minusYears(1);
        LocalDate previousEnd = to.minusYears(1);
        EnrollmentSummary previousSummary = summarizeEnrollments(
                enrollmentRepository.countByStatusAndRegistrationDate(tenant, previousStart, previousEnd));

        return EnrollmentStatsDto.builder()
                .yield(summary.yield())
                .retentionRate(null)
                .totalApplications(summary.total())
                .confirmedEnrollments(summary.confirmed())
                .periodStart(from)
                .periodEnd(to)
                .previousPeriodStart(previousStart)
                .previousPeriodEnd(previousEnd)
                .previousPeriodYield(previousSummary.yield())
                .yieldChangePoints(summary.yield() == null || previousSummary.yield() == null
                        ? null : (summary.yield() - previousSummary.yield()) * 100.0)
                .statusBreakdown(statusCounts.stream()
                        .map(v -> new EnrollmentStatsDto.StatusCount(v.getStatus(), v.getCount()))
                        .collect(Collectors.toList()))
                .enrollmentByLevel(enrollmentRepository.countByLevelAndRegistrationDate(tenant, from, to).stream()
                        .map(v -> new EnrollmentStatsDto.LevelCount(v.getLevel(), v.getCount()))
                        .sorted(java.util.Comparator.comparingLong(EnrollmentStatsDto.LevelCount::getCount).reversed())
                        .collect(Collectors.toList()))
                .build();
    }

    public EnrollmentCapacityReportDto getEnrollmentCapacity(String tenant, String schoolYear) {
        if (schoolYear == null || schoolYear.isBlank()) {
            throw new IllegalArgumentException("A school year is required for the enrollment capacity report");
        }
        if (nearCapacityThresholdPercent < 1 || nearCapacityThresholdPercent > 100) {
            throw new IllegalStateException(
                    "edyra.pilot.enrollment.capacity.warning-threshold-percent must be between 1 and 100");
        }

        List<SchoolClassRepository.CapacityClassView> classProjections =
                schoolClassRepository.findCapacityClasses(tenant, schoolYear, IEnumClassStatus.Types.ACTIVE);
        Map<String, CapacityClassAccumulator> classes = new LinkedHashMap<>();
        Map<String, CapacityLevelAccumulator> levels = new LinkedHashMap<>();

        for (SchoolClassRepository.CapacityClassView projection : classProjections) {
            Integer capacity = positiveCapacity(projection.getClassCapacity());
            CapacityClassAccumulator accumulator = new CapacityClassAccumulator(
                    projection.getCode(), projection.getName(), projection.getSchoolLevel(),
                    projection.getSchoolLevelName(), capacity,
                    capacity == null
                            ? EnrollmentCapacityReportDto.CapacitySource.UNKNOWN
                            : EnrollmentCapacityReportDto.CapacitySource.SCHOOL_CLASS);
            classes.put(projection.getCode(), accumulator);

            if (projection.getSchoolLevel() != null && !projection.getSchoolLevel().isBlank()) {
                CapacityLevelAccumulator level = levels.computeIfAbsent(projection.getSchoolLevel(),
                        ignored -> new CapacityLevelAccumulator(
                                projection.getSchoolLevel(), projection.getSchoolLevelName(),
                                positiveCapacity(projection.getLevelCapacity())));
            }
        }

        for (EnrollmentRepository.ClassStatusCountView count :
                enrollmentRepository.countActiveAssignmentsByStatus(tenant, schoolYear)) {
            CapacityClassAccumulator classAccumulator = classes.get(count.getSchoolClass());
            if (classAccumulator != null && count.getStatus() != null) {
                classAccumulator.counts.add(count.getStatus(), count.getRepeating(), safeCount(count.getCount()));
            }
        }

        for (CapacityClassAccumulator schoolClass : classes.values()) {
            CapacityLevelAccumulator level = levels.get(schoolClass.levelCode);
            if (level != null) {
                level.addClass(schoolClass);
            }
        }

        List<EnrollmentCapacityReportDto.ClassCapacity> classRows = classes.values().stream()
                .map(accumulator -> accumulator.toDto(nearCapacityThresholdPercent))
                .toList();
        List<EnrollmentCapacityReportDto.LevelCapacity> levelRows = levels.values().stream()
                .map(accumulator -> accumulator.toDto(nearCapacityThresholdPercent))
                .toList();
        long unassignedPending = enrollmentRepository.countUnassignedPendingByTenantAndSchoolYear(
                tenant, schoolYear, CAPACITY_PENDING_STATUSES);

        return EnrollmentCapacityReportDto.builder()
                .schoolYear(schoolYear)
                .nearCapacityThresholdPercent(nearCapacityThresholdPercent)
                .unassignedPendingCount(unassignedPending)
                .classes(classRows)
                .levels(levelRows)
                .build();
    }

    public AcademicStatsDto getAcademicStats(String tenant) {
        long activeEnrollments = enrollmentRepository.countByStatus(tenant).stream()
                .filter(v -> IEnumEnrollmentStatus.Types.CONFIRMED.name().equals(v.getStatus())
                        || IEnumEnrollmentStatus.Types.PARTIALLY_PAID.name().equals(v.getStatus())
                        || IEnumEnrollmentStatus.Types.PAID.name().equals(v.getStatus()))
                .mapToLong(EnrollmentRepository.StatusCountView::getCount)
                .sum();
        return AcademicStatsDto.builder()
                .averageGrade(null)
                .successRate(null)
                .activeEnrollments(activeEnrollments)
                .totalSubjects(subjectRepository.countByTenant(tenant))
                .totalRooms(roomRepository.countByTenant(tenant))
                .activeTimetables(timeTableRepository.countActiveByTenant(tenant))
                .build();
    }

    public FinanceStatsDto getFinanceStats(String tenant, LocalDate from, LocalDate to) {
        BigDecimal revenue = amount(paymentRepository.sumAmountByTenant(tenant, from, to));
        LocalDate previousStart = from.minusYears(1);
        LocalDate previousEnd = to.minusYears(1);
        BigDecimal previousRevenue = amount(paymentRepository.sumAmountByTenant(tenant, previousStart, previousEnd));
        BudgetRepository.BudgetSummaryView budgetSummary = budgetRepository.findSummaryByTenant(tenant);
        BigDecimal planned = budgetSummary == null ? null : budgetSummary.getPlanned();
        BigDecimal actual = budgetSummary == null ? null : budgetSummary.getActual();
        Double usedPct = planned == null || actual == null || planned.compareTo(BigDecimal.ZERO) <= 0
                ? null
                : actual.multiply(BigDecimal.valueOf(100))
                        .divide(planned, 2, RoundingMode.HALF_UP).doubleValue();
        Double revenueChange = revenue == null || previousRevenue == null
                || previousRevenue.compareTo(BigDecimal.ZERO) == 0
                ? null
                : revenue.subtract(previousRevenue).multiply(BigDecimal.valueOf(100))
                        .divide(previousRevenue, 2, RoundingMode.HALF_UP).doubleValue();

        return FinanceStatsDto.builder()
                .totalRevenue(revenue)
                .previousPeriodRevenue(previousRevenue)
                .revenueChangePercentage(revenueChange)
                .periodStart(from)
                .periodEnd(to)
                .previousPeriodStart(previousStart)
                .previousPeriodEnd(previousEnd)
                .plannedBudget(planned)
                .actualBudget(actual)
                .budgetUsedPercentage(usedPct)
                .budgetTrends(budgetRepository.findTrendsByTenant(tenant).stream()
                        .map(v -> new FinanceStatsDto.BudgetTrend(v.getYear(), v.getPlanned(), v.getActual()))
                        .sorted(java.util.Comparator.comparingInt(FinanceStatsDto.BudgetTrend::getYear))
                        .collect(Collectors.toList()))
                .build();
    }

    public FinanceComparisonDto getFinanceComparison(
            String tenant, Integer budgetYear, LocalDate from, LocalDate to) {
        String currency = "EUR";
        BudgetRepository.FinanceComparisonBudgetView approved =
                budgetRepository.findApprovedComparisonBudgets(tenant, budgetYear, from, to, currency);
        BudgetLineItemRepository.FinanceComparisonLineItemsView lineItems =
                budgetLineItemRepository.findApprovedComparisonLineItems(
                        tenant, budgetYear, from, to, currency,
                        IEnumLineType.Types.EXPENSE, IEnumLineType.Types.REVENUE);
        PaymentRepository.FinanceComparisonRevenueView revenue =
                paymentRepository.findRevenueForComparison(tenant, from, to);

        long approvedCount = approved == null || approved.getBudgetCount() == null
                ? 0 : approved.getBudgetCount();
        long plannedExpenseCount = lineItems == null || lineItems.getPlannedExpenseCount() == null
                ? 0 : lineItems.getPlannedExpenseCount();
        long actualExpenseCount = lineItems == null || lineItems.getActualExpenseCount() == null
                ? 0 : lineItems.getActualExpenseCount();
        long plannedRevenueCount = lineItems == null || lineItems.getPlannedRevenueCount() == null
                ? 0 : lineItems.getPlannedRevenueCount();
        long paymentCount = revenue == null || revenue.getPaymentCount() == null
                ? 0 : revenue.getPaymentCount();

        BigDecimal plannedExpenses = approvedCount == 0 ? null
                : valueForCount(lineItems == null ? null : lineItems.getPlannedExpenses(), plannedExpenseCount);
        BigDecimal actualExpenses = approvedCount == 0 ? null
                : valueForCount(lineItems == null ? null : lineItems.getActualExpenses(), actualExpenseCount);
        BigDecimal plannedRevenue = approvedCount == 0 ? null
                : valueForCount(lineItems == null ? null : lineItems.getPlannedRevenue(), plannedRevenueCount);
        BigDecimal receivedRevenue = paymentCount == 0 ? BigDecimal.ZERO
                : revenue.getAmount() == null ? null : BigDecimal.valueOf(revenue.getAmount());

        BigDecimal expenseVariance = variance(actualExpenses, plannedExpenses);
        BigDecimal revenueVariance = variance(receivedRevenue, plannedRevenue);
        return FinanceComparisonDto.builder()
                .budgetYear(budgetYear)
                .periodStart(from)
                .periodEnd(to)
                .currency(currency)
                .organizationalScope(tenant)
                .approvedAnnualBudget(approvedCount == 0 ? null : approved.getApprovedAmount())
                .plannedExpenses(plannedExpenses)
                .actualExpenses(actualExpenses)
                .expenseVariance(expenseVariance)
                .expenseVariancePercentage(variancePercentage(expenseVariance, plannedExpenses))
                .plannedRevenue(plannedRevenue)
                .receivedRevenue(receivedRevenue)
                .revenueVariance(revenueVariance)
                .revenueVariancePercentage(variancePercentage(revenueVariance, plannedRevenue))
                .approvedBudgetCount(approvedCount)
                .budgetLineItemCount(lineItems == null || lineItems.getLineItemCount() == null
                        ? 0 : lineItems.getLineItemCount())
                .paymentCount(paymentCount)
                .build();
    }

    private BigDecimal valueForCount(BigDecimal amount, long count) {
        return count == 0 ? BigDecimal.ZERO : amount;
    }

    private BigDecimal variance(BigDecimal actual, BigDecimal planned) {
        return actual == null || planned == null ? null : actual.subtract(planned);
    }

    private BigDecimal variancePercentage(BigDecimal variance, BigDecimal planned) {
        return variance == null || planned == null || planned.compareTo(BigDecimal.ZERO) == 0
                ? null
                : variance.multiply(BigDecimal.valueOf(100))
                        .divide(planned, 2, RoundingMode.HALF_UP);
    }

    public StaffStatsDto getStaffStats(String tenant) {
        return StaffStatsDto.builder()
                .totalStaff(staffRepository.countActiveStaff(tenant))
                .totalTeachers(teacherRepository.countActiveTeachers(tenant))
                .workloadByDepartment(timeTableSlotRepository.findWorkloadByDepartment(tenant).stream()
                        .map(v -> new StaffStatsDto.DepartmentWorkload(v.getDepartment(), v.getAvgHours()))
                        .collect(Collectors.toList()))
                .build();
    }

    public OperationsStatsDto getOperationsStats(String tenant) {
        return getOperationsStats(tenant, 0, OperationsStatsDto.DEFAULT_RECENT_ACTIVITIES_PAGE_SIZE);
    }

    public OperationsStatsDto getOperationsStats(String tenant, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Activity page must not be negative");
        }
        if (size < 1 || size > OperationsStatsDto.MAX_RECENT_ACTIVITIES_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Activity page size must be between 1 and "
                            + OperationsStatsDto.MAX_RECENT_ACTIVITIES_PAGE_SIZE);
        }

        long openRooms = roomRepository.countByTenantAndStatus(tenant, IEnumRoomStatus.Types.AVAILABLE)
                + roomRepository.countByTenantAndStatus(tenant, IEnumRoomStatus.Types.OCCUPIED);
        long occupiedRooms = roomRepository.countByTenantAndStatus(tenant, IEnumRoomStatus.Types.OCCUPIED);
        Double averageProgress = projectRepository.averageProgressByTenant(tenant);
        Page<Message> activityPage = messageRepository.findByTenantAndStatusOrderByRecent(
                tenant, IEnumMessageStatus.Types.SENT, PageRequest.of(page, size));
        List<OperationsStatsDto.RecentActivity> recentActivities = activityPage.getContent().stream()
                .map(message -> OperationsStatsDto.RecentActivity.builder()
                        .actor(message.getSender())
                        .action(IEnumMessageStatus.Types.SENT.name())
                        .description(message.getTitle())
                        .occurredAt(message.getSendDate())
                        .build())
                .toList();
        return OperationsStatsDto.builder()
                .roomUtilizationRate(openRooms == 0 ? null : rate(occupiedRooms, openRooms))
                .activeProjects(projectRepository.countActiveByTenant(tenant))
                .averageProjectProgress(averageProgress)
                .recentActivities(recentActivities)
                .recentActivitiesPage(activityPage.getNumber())
                .recentActivitiesTotalPages(activityPage.getTotalPages())
                .recentActivitiesTotalElements(activityPage.getTotalElements())
                .recentActivitiesPageSize(activityPage.getSize())
                .build();
    }

    public StudentGeographicStatsDto getStudentGeographicStats(String tenant) {
        List<StudentLocationCountView> counts = studentRepository.findLocationCountsByTenant(tenant);
        return StudentGeographicStatsDto.builder()
                .locationBreakdown(counts.stream()
                        .map(v -> {
                            eu.isygoit.util.CityCoordinates.Position position = eu.isygoit.util.CityCoordinates.find(v.getCity()).orElse(null);
                            return StudentGeographicStatsDto.LocationCount.builder()
                                    .city(v.getCity())
                                    .postalCode(v.getPostalCode())
                                    .country(v.getCountry())
                                    .count(v.getCount())
                                    .latitude(position == null ? null : position.latitude())
                                    .longitude(position == null ? null : position.longitude())
                                    .build();
                        })
                        .collect(Collectors.toList()))
                .build();
    }

    public TeacherGeographicStatsDto getTeacherGeographicStats(String tenant) {
        List<TeacherLocationCountView> counts = teacherRepository.findLocationCountsByTenant(tenant);
        return TeacherGeographicStatsDto.builder()
                .locationBreakdown(counts.stream()
                        .map(v -> {
                            eu.isygoit.util.CityCoordinates.Position position = eu.isygoit.util.CityCoordinates.find(v.getCity()).orElse(null);
                            return TeacherGeographicStatsDto.LocationCount.builder()
                                    .city(v.getCity())
                                    .postalCode(v.getPostalCode())
                                    .country(v.getCountry())
                                    .count(v.getCount())
                                    .latitude(position == null ? null : position.latitude())
                                    .longitude(position == null ? null : position.longitude())
                                    .build();
                        })
                        .collect(Collectors.toList()))
                .build();
    }

    public StaffGeographicStatsDto getStaffGeographicStats(String tenant) {
        List<StaffRepository.StaffLocationCountView> counts = staffRepository.findNonTeacherLocationCountsByTenant(tenant);
        return StaffGeographicStatsDto.builder()
                .locationBreakdown(counts.stream()
                        .map(v -> {
                            eu.isygoit.util.CityCoordinates.Position position = eu.isygoit.util.CityCoordinates.find(v.getCity()).orElse(null);
                            return StaffGeographicStatsDto.LocationCount.builder()
                                    .city(v.getCity())
                                    .postalCode(v.getPostalCode())
                                    .country(v.getCountry())
                                    .count(v.getCount())
                                    .latitude(position == null ? null : position.latitude())
                                    .longitude(position == null ? null : position.longitude())
                                    .build();
                        })
                        .collect(Collectors.toList()))
                .build();
    }

    private static Integer positiveCapacity(Integer capacity) {
        return capacity != null && capacity > 0 ? capacity : null;
    }

    private static long safeCount(Long count) {
        return count == null ? 0 : count;
    }

    private static Double occupancy(long count, Integer capacity) {
        if (capacity == null || capacity <= 0) {
            return null;
        }
        return Math.round(count * 10000.0 / capacity) / 100.0;
    }

    private static EnrollmentCapacityReportDto.CapacityAlert alert(
            Integer capacity, long confirmed, long pending, int thresholdPercent) {
        if (capacity == null || capacity <= 0) {
            return EnrollmentCapacityReportDto.CapacityAlert.UNKNOWN;
        }
        long projected = confirmed + pending;
        if (projected > capacity) {
            return EnrollmentCapacityReportDto.CapacityAlert.OVER_CAPACITY;
        }
        if (projected == capacity) {
            return EnrollmentCapacityReportDto.CapacityAlert.AT_CAPACITY;
        }
        if (projected * 100.0 / capacity >= thresholdPercent) {
            return EnrollmentCapacityReportDto.CapacityAlert.NEAR_CAPACITY;
        }
        return EnrollmentCapacityReportDto.CapacityAlert.NORMAL;
    }

    private static class EnrollmentCounts {
        private final EnumMap<IEnumEnrollmentStatus.Types, Long> statuses =
                new EnumMap<>(IEnumEnrollmentStatus.Types.class);
        private long confirmed;
        private long pending;
        private long repeating;

        private void add(IEnumEnrollmentStatus.Types status, Boolean isRepeating, long count) {
            statuses.merge(status, count, Long::sum);
            if (CAPACITY_COMMITTED_STATUSES.contains(status)) {
                confirmed += count;
                if (Boolean.TRUE.equals(isRepeating)) {
                    repeating += count;
                }
            } else if (CAPACITY_PENDING_STATUSES.contains(status)) {
                pending += count;
                if (Boolean.TRUE.equals(isRepeating)) {
                    repeating += count;
                }
            }
        }

        private void merge(EnrollmentCounts other) {
            other.statuses.forEach((status, count) -> statuses.merge(status, count, Long::sum));
            confirmed += other.confirmed;
            pending += other.pending;
            repeating += other.repeating;
        }

        private Map<String, Long> statusBreakdown() {
            Map<String, Long> result = new LinkedHashMap<>();
            for (IEnumEnrollmentStatus.Types status : IEnumEnrollmentStatus.Types.values()) {
                result.put(status.name(), statuses.getOrDefault(status, 0L));
            }
            return result;
        }
    }

    private static class CapacityClassAccumulator {
        private final String code;
        private final String name;
        private final String levelCode;
        private final String levelName;
        private final Integer capacity;
        private final EnrollmentCapacityReportDto.CapacitySource capacitySource;
        private final EnrollmentCounts counts = new EnrollmentCounts();

        private CapacityClassAccumulator(String code, String name, String levelCode, String levelName,
                                         Integer capacity,
                                         EnrollmentCapacityReportDto.CapacitySource capacitySource) {
            this.code = code;
            this.name = name;
            this.levelCode = levelCode;
            this.levelName = levelName;
            this.capacity = capacity;
            this.capacitySource = capacitySource;
        }

        private EnrollmentCapacityReportDto.ClassCapacity toDto(int thresholdPercent) {
            return EnrollmentCapacityReportDto.ClassCapacity.builder()
                    .code(code)
                    .name(name)
                    .schoolLevel(levelCode)
                    .schoolLevelName(levelName)
                    .capacity(capacity)
                    .capacitySource(capacitySource)
                    .confirmedCount(counts.confirmed)
                    .pendingCount(counts.pending)
                    .reEnrolledCount(counts.repeating)
                    .occupancyPercent(occupancy(counts.confirmed, capacity))
                    .projectedOccupancyPercent(occupancy(counts.confirmed + counts.pending, capacity))
                    .alert(alert(capacity, counts.confirmed, counts.pending, thresholdPercent))
                    .enrollmentCountsByStatus(counts.statusBreakdown())
                    .build();
        }
    }

    private static class CapacityLevelAccumulator {
        private final String code;
        private final String name;
        private final Integer configuredCapacity;
        private final EnrollmentCounts counts = new EnrollmentCounts();
        private int classCount;
        private long summedClassCapacity;
        private boolean allClassCapacitiesKnown = true;

        private CapacityLevelAccumulator(String code, String name, Integer configuredCapacity) {
            this.code = code;
            this.name = name;
            this.configuredCapacity = configuredCapacity;
        }

        private void addClass(CapacityClassAccumulator schoolClass) {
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
                    ? Math.toIntExact(summedClassCapacity)
                    : null;
        }

        private EnrollmentCapacityReportDto.CapacitySource capacitySource() {
            if (configuredCapacity != null) {
                return EnrollmentCapacityReportDto.CapacitySource.SCHOOL_LEVEL;
            }
            return classCount > 0 && allClassCapacitiesKnown
                    ? EnrollmentCapacityReportDto.CapacitySource.SUM_OF_CLASSES
                    : EnrollmentCapacityReportDto.CapacitySource.UNKNOWN;
        }

        private EnrollmentCapacityReportDto.LevelCapacity toDto(int thresholdPercent) {
            Integer capacity = capacity();
            return EnrollmentCapacityReportDto.LevelCapacity.builder()
                    .code(code)
                    .name(name)
                    .capacity(capacity)
                    .capacitySource(capacitySource())
                    .confirmedCount(counts.confirmed)
                    .pendingCount(counts.pending)
                    .reEnrolledCount(counts.repeating)
                    .occupancyPercent(occupancy(counts.confirmed, capacity))
                    .projectedOccupancyPercent(occupancy(counts.confirmed + counts.pending, capacity))
                    .alert(alert(capacity, counts.confirmed, counts.pending, thresholdPercent))
                    .enrollmentCountsByStatus(counts.statusBreakdown())
                    .build();
        }
    }

    private long calculatePendingTasks(String tenant) {
        List<EnrollmentRepository.StatusCountView> counts = enrollmentRepository.countByStatus(tenant);
        return counts.stream()
                .filter(v -> IEnumEnrollmentStatus.Types.PROMISE.name().equals(v.getStatus()) ||
                             IEnumEnrollmentStatus.Types.PRE_ENROLLED.name().equals(v.getStatus()) ||
                             IEnumEnrollmentStatus.Types.WAITING_LIST.name().equals(v.getStatus()))
                .mapToLong(EnrollmentRepository.StatusCountView::getCount)
                .sum();
    }

    private EnrollmentSummary summarizeEnrollments(List<EnrollmentRepository.StatusCountView> counts) {
        long total = 0;
        long confirmed = 0;
        for (EnrollmentRepository.StatusCountView count : counts) {
            long value = count.getCount() == null ? 0 : count.getCount();
            total += value;
            if (IEnumEnrollmentStatus.Types.CONFIRMED.name().equals(count.getStatus())
                    || IEnumEnrollmentStatus.Types.PAID.name().equals(count.getStatus())
                    || IEnumEnrollmentStatus.Types.PARTIALLY_PAID.name().equals(count.getStatus())) {
                confirmed += value;
            }
        }
        return new EnrollmentSummary(total, confirmed, total == 0 ? null : confirmed / (double) total);
    }

    private double rate(long numerator, long denominator) {
        return denominator == 0 ? 0.0 : numerator * 100.0 / denominator;
    }

    private BigDecimal amount(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    private record EnrollmentSummary(long total, long confirmed, Double yield) {
    }
}
