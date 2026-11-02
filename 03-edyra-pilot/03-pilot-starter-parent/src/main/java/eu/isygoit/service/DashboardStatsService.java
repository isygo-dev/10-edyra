package eu.isygoit.service;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumEnrollmentStatus;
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
import java.time.LocalDateTime;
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

    @Cacheable(value = "dashboard_executive", key = "#tenant")
    public ExecutiveOverviewStatsDto getExecutiveOverview(String tenant) {
        return ExecutiveOverviewStatsDto.builder()
                .totalStudents(studentRepository.countActiveStudents(tenant))
                .totalTeachers(teacherRepository.countActiveTeachers(tenant))
                .totalClasses(schoolClassRepository.countActiveByTenant(tenant))
                .activeIncidents(incidentRepository.countActiveIncidents(tenant))
                .pendingTasks(calculatePendingTasks(tenant))
                .attendanceRate(null) // MISSING
                .build();
    }

    public EnrollmentStatsDto getEnrollmentStats(String tenant, LocalDate from, LocalDate to) {
        List<EnrollmentRepository.StatusCountView> statusCounts = enrollmentRepository.countByStatus(tenant);
        
        long confirmed = 0;
        long totalApplied = 0;
        for (EnrollmentRepository.StatusCountView view : statusCounts) {
            if (IEnumEnrollmentStatus.Types.CONFIRMED.name().equals(view.getStatus()) ||
                IEnumEnrollmentStatus.Types.PAID.name().equals(view.getStatus()) ||
                IEnumEnrollmentStatus.Types.PARTIALLY_PAID.name().equals(view.getStatus())) {
                confirmed += view.getCount();
            }
            totalApplied += view.getCount();
        }

        double yield = totalApplied > 0 ? (double) confirmed / totalApplied : 0;

        return EnrollmentStatsDto.builder()
                .yield(yield)
                .retentionRate(0.0) // Requires historical comparison logic
                .statusBreakdown(statusCounts.stream()
                        .map(v -> new EnrollmentStatsDto.StatusCount(v.getStatus(), v.getCount()))
                        .collect(Collectors.toList()))
                .enrollmentByLevel(enrollmentRepository.countByLevel(tenant).stream()
                        .map(v -> new EnrollmentStatsDto.LevelCount(v.getLevel(), v.getCount()))
                        .collect(Collectors.toList()))
                .build();
    }

    public AcademicStatsDto getAcademicStats(String tenant) {
        return AcademicStatsDto.builder()
                .averageGrade(null) // MISSING
                .successRate(null) // MISSING
                .totalSubjects(subjectRepository.countByTenant(tenant))
                .totalRooms(roomRepository.countByTenant(tenant))
                .activeTimetables(timeTableRepository.countActiveByTenant(tenant))
                .build();
    }

    public FinanceStatsDto getFinanceStats(String tenant, LocalDate from, LocalDate to) {
        BigDecimal revenue = paymentRepository.sumAmountByTenant(tenant, from, to);
        BudgetRepository.BudgetSummaryView budgetSummary = budgetRepository.findSummaryByTenant(tenant);
        
        BigDecimal planned = budgetSummary != null ? budgetSummary.getPlanned() : BigDecimal.ZERO;
        BigDecimal actual = budgetSummary != null ? budgetSummary.getActual() : BigDecimal.ZERO;
        double usedPct = (planned != null && planned.compareTo(BigDecimal.ZERO) > 0) 
                ? actual.multiply(new BigDecimal(100)).divide(planned, 2, RoundingMode.HALF_UP).doubleValue() 
                : 0;

        return FinanceStatsDto.builder()
                .totalRevenue(revenue != null ? revenue : BigDecimal.ZERO)
                .plannedBudget(planned)
                .actualBudget(actual)
                .budgetUsedPercentage(usedPct)
                .budgetTrends(budgetRepository.findTrendsByTenant(tenant).stream()
                        .map(v -> new FinanceStatsDto.BudgetTrend(v.getYear(), v.getPlanned(), v.getActual()))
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
        // Room utilization would ideally be based on TimeTableSlot room occupancy vs capacity
        // For now, simplified placeholder
        return OperationsStatsDto.builder()
                .roomUtilizationRate(0.0) // MISSING capacity field in Room to calculate this properly
                .activeProjects(projectRepository.count()) // Assumed project count for tenant
                .averageProjectProgress(0.0)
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
}
