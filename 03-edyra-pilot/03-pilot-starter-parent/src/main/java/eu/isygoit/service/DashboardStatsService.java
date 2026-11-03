package eu.isygoit.service;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumRoomStatus;
import eu.isygoit.repository.*;
import eu.isygoit.repository.StudentRepository.StudentLocationCountView;
import eu.isygoit.repository.TeacherRepository.TeacherLocationCountView;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
public class DashboardStatsService {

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
        long openRooms = roomRepository.countByTenantAndStatus(tenant, IEnumRoomStatus.Types.AVAILABLE)
                + roomRepository.countByTenantAndStatus(tenant, IEnumRoomStatus.Types.OCCUPIED);
        long occupiedRooms = roomRepository.countByTenantAndStatus(tenant, IEnumRoomStatus.Types.OCCUPIED);
        Double averageProgress = projectRepository.averageProgressByTenant(tenant);
        return OperationsStatsDto.builder()
                .roomUtilizationRate(openRooms == 0 ? null : rate(occupiedRooms, openRooms))
                .activeProjects(projectRepository.countActiveByTenant(tenant))
                .averageProjectProgress(averageProgress)
                .recentActivities(new ArrayList<>())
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
