package eu.isygoit.service;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.model.Message;
import eu.isygoit.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardStatsServiceTest {

    private final String TENANT = "test-tenant";
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private SchoolClassRepository schoolClassRepository;
    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private StudentAttendanceRepository studentAttendanceRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private BudgetRepository budgetRepository;
    @Mock
    private BudgetLineItemRepository budgetLineItemRepository;
    @Mock
    private StaffRepository staffRepository;
    @Mock
    private TimeTableSlotRepository timeTableSlotRepository;
    @Mock
    private SubjectRepository subjectRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private TimeTableRepository timeTableRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private MessageRepository messageRepository;
    @InjectMocks
    private DashboardStatsService dashboardStatsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetExecutiveOverview() {
        when(studentRepository.countActiveStudents(TENANT)).thenReturn(100L);
        when(teacherRepository.countActiveTeachers(TENANT)).thenReturn(10L);
        when(schoolClassRepository.countActiveByTenant(TENANT)).thenReturn(5L);
        when(incidentRepository.countActiveIncidents(TENANT)).thenReturn(2L);
        when(enrollmentRepository.countByStatus(TENANT)).thenReturn(Collections.emptyList());
        when(studentAttendanceRepository.countByTenantAndDateRange(anyString(), any(), any())).thenReturn(100L);
        when(studentAttendanceRepository.countPresentByTenantAndDateRange(anyString(), any(), any())).thenReturn(92L);

        ExecutiveOverviewStatsDto result = dashboardStatsService.getExecutiveOverview(TENANT);

        assertNotNull(result);
        assertEquals(100L, result.getTotalStudents());
        assertEquals(10L, result.getTotalTeachers());
        assertEquals(5L, result.getTotalClasses());
        assertEquals(2L, result.getActiveIncidents());
        assertEquals(92.0, result.getAttendanceRate(), 0.001);
        assertNotNull(result.getAttendancePeriodStart());
        assertNotNull(result.getAttendancePeriodEnd());
    }

    @Test
    void testGetEnrollmentStats() {
        EnrollmentRepository.StatusCountView status1 = mock(EnrollmentRepository.StatusCountView.class);
        when(status1.getStatus()).thenReturn("CONFIRMED");
        when(status1.getCount()).thenReturn(80L);

        EnrollmentRepository.StatusCountView status2 = mock(EnrollmentRepository.StatusCountView.class);
        when(status2.getStatus()).thenReturn("PROMISE");
        when(status2.getCount()).thenReturn(20L);

        EnrollmentRepository.StatusCountView previousConfirmed = mock(EnrollmentRepository.StatusCountView.class);
        when(previousConfirmed.getStatus()).thenReturn("CONFIRMED");
        when(previousConfirmed.getCount()).thenReturn(60L);

        EnrollmentRepository.StatusCountView previousPromise = mock(EnrollmentRepository.StatusCountView.class);
        when(previousPromise.getStatus()).thenReturn("PROMISE");
        when(previousPromise.getCount()).thenReturn(40L);

        when(enrollmentRepository.countByStatusAndRegistrationDate(anyString(), any(), any()))
                .thenReturn(Arrays.asList(status1, status2), Arrays.asList(previousConfirmed, previousPromise));
        when(enrollmentRepository.countByLevelAndRegistrationDate(anyString(), any(), any()))
                .thenReturn(Collections.emptyList());

        LocalDate from = LocalDate.of(2025, 2, 1);
        LocalDate to = LocalDate.of(2025, 2, 28);
        EnrollmentStatsDto result = dashboardStatsService.getEnrollmentStats(TENANT, from, to);

        assertNotNull(result);
        assertEquals(0.8, result.getYield(), 0.001); // 80 / 100
        assertEquals(100L, result.getTotalApplications());
        assertEquals(80L, result.getConfirmedEnrollments());
        assertEquals(0.6, result.getPreviousPeriodYield(), 0.001);
        assertEquals(20.0, result.getYieldChangePoints(), 0.001);
        assertEquals(2, result.getStatusBreakdown().size());
        assertEquals(from, result.getPeriodStart());
        assertEquals(to, result.getPeriodEnd());
        assertEquals(from.minusYears(1), result.getPreviousPeriodStart());
        assertEquals(to.minusYears(1), result.getPreviousPeriodEnd());
    }

    @Test
    void getEnrollmentCapacitySeparatesStatusCountsAndLeavesUnknownCapacityUnknown() {
        ReflectionTestUtils.setField(dashboardStatsService, "nearCapacityThresholdPercent", 80);

        SchoolClassRepository.CapacityClassView classA = mock(SchoolClassRepository.CapacityClassView.class);
        when(classA.getCode()).thenReturn("A");
        when(classA.getName()).thenReturn("Classe A");
        when(classA.getSchoolLevel()).thenReturn("L1");
        when(classA.getSchoolLevelName()).thenReturn("Niveau 1");
        when(classA.getClassCapacity()).thenReturn(15);
        when(classA.getLevelCapacity()).thenReturn(40);

        SchoolClassRepository.CapacityClassView classB = mock(SchoolClassRepository.CapacityClassView.class);
        when(classB.getCode()).thenReturn("B");
        when(classB.getName()).thenReturn("Classe B");
        when(classB.getSchoolLevel()).thenReturn("L1");
        when(classB.getSchoolLevelName()).thenReturn("Niveau 1");
        when(classB.getClassCapacity()).thenReturn(null);
        when(classB.getLevelCapacity()).thenReturn(40);
        when(schoolClassRepository.findCapacityClasses(TENANT, "2026", eu.isygoit.enums.IEnumClassStatus.Types.ACTIVE))
                .thenReturn(List.of(classA, classB));

        List<EnrollmentRepository.ClassStatusCountView> statusCounts = List.of(
                classCount("A", IEnumEnrollmentStatus.Types.CONFIRMED, false, 5),
                classCount("A", IEnumEnrollmentStatus.Types.CONFIRMED, true, 3),
                classCount("A", IEnumEnrollmentStatus.Types.PARTIALLY_PAID, true, 1),
                classCount("A", IEnumEnrollmentStatus.Types.PAID, true, 1),
                classCount("A", IEnumEnrollmentStatus.Types.PROMISE, false, 2),
                classCount("A", IEnumEnrollmentStatus.Types.PRE_ENROLLED, false, 1),
                classCount("A", IEnumEnrollmentStatus.Types.REJECTED, false, 1),
                classCount("B", IEnumEnrollmentStatus.Types.CONFIRMED, false, 2));
        when(enrollmentRepository.countActiveAssignmentsByStatus(TENANT, "2026")).thenReturn(statusCounts);
        when(enrollmentRepository.countUnassignedPendingByTenantAndSchoolYear(
                TENANT, "2026", Set.of(
                        IEnumEnrollmentStatus.Types.PROMISE,
                        IEnumEnrollmentStatus.Types.PRE_ENROLLED,
                        IEnumEnrollmentStatus.Types.WAITING_LIST)))
                .thenReturn(4L);

        EnrollmentCapacityReportDto result = dashboardStatsService.getEnrollmentCapacity(TENANT, "2026");

        EnrollmentCapacityReportDto.ClassCapacity rowA = result.getClasses().get(0);
        assertEquals(10L, rowA.getConfirmedCount());
        assertEquals(3L, rowA.getPendingCount());
        assertEquals(5L, rowA.getReEnrolledCount());
        assertEquals(66.67, rowA.getOccupancyPercent());
        assertEquals(86.67, rowA.getProjectedOccupancyPercent());
        assertEquals(EnrollmentCapacityReportDto.CapacityAlert.NEAR_CAPACITY, rowA.getAlert());
        assertEquals(1L, rowA.getEnrollmentCountsByStatus().get("REJECTED"));

        EnrollmentCapacityReportDto.ClassCapacity rowB = result.getClasses().get(1);
        assertNull(rowB.getCapacity());
        assertNull(rowB.getOccupancyPercent());
        assertEquals(EnrollmentCapacityReportDto.CapacitySource.UNKNOWN, rowB.getCapacitySource());
        assertEquals(EnrollmentCapacityReportDto.CapacityAlert.UNKNOWN, rowB.getAlert());

        EnrollmentCapacityReportDto.LevelCapacity level = result.getLevels().get(0);
        assertEquals(40, level.getCapacity());
        assertEquals(EnrollmentCapacityReportDto.CapacitySource.SCHOOL_LEVEL, level.getCapacitySource());
        assertEquals(12L, level.getConfirmedCount());
        assertEquals(3L, level.getPendingCount());
        assertEquals(4L, result.getUnassignedPendingCount());
        assertEquals(80, result.getNearCapacityThresholdPercent());
    }

    @Test
    void getEnrollmentCapacityRejectsInvalidConfiguredThreshold() {
        ReflectionTestUtils.setField(dashboardStatsService, "nearCapacityThresholdPercent", 101);

        assertThrows(IllegalStateException.class,
                () -> dashboardStatsService.getEnrollmentCapacity(TENANT, "2026"));
    }

    @Test
    void testGetAcademicStats() {
        when(subjectRepository.countByTenant(TENANT)).thenReturn(15L);
        when(roomRepository.countByTenant(TENANT)).thenReturn(10L);
        when(timeTableRepository.countActiveByTenant(TENANT)).thenReturn(3L);
        when(enrollmentRepository.countByStatus(TENANT)).thenReturn(Collections.emptyList());

        AcademicStatsDto result = dashboardStatsService.getAcademicStats(TENANT);

        assertNotNull(result);
        assertEquals(15L, result.getTotalSubjects());
        assertEquals(10L, result.getTotalRooms());
        assertEquals(3L, result.getActiveTimetables());
        assertEquals(0L, result.getActiveEnrollments());
        assertNull(result.getAverageGrade()); // MISSING
    }

    @Test
    void testGetFinanceStats() {
        when(paymentRepository.sumAmountByTenant(anyString(), any(), any())).thenReturn(5000.0, 2500.0);

        BudgetRepository.BudgetSummaryView summary = mock(BudgetRepository.BudgetSummaryView.class);
        when(summary.getPlanned()).thenReturn(new BigDecimal("10000"));
        when(summary.getActual()).thenReturn(new BigDecimal("6000"));

        when(budgetRepository.findSummaryByTenant(TENANT)).thenReturn(summary);
        when(budgetRepository.findTrendsByTenant(TENANT)).thenReturn(Collections.emptyList());

        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 1, 31);
        FinanceStatsDto result = dashboardStatsService.getFinanceStats(TENANT, from, to);

        assertNotNull(result);
        assertEquals(0, result.getTotalRevenue().compareTo(new BigDecimal("5000")));
        assertEquals(0, result.getPreviousPeriodRevenue().compareTo(new BigDecimal("2500")));
        assertEquals(100.0, result.getRevenueChangePercentage(), 0.001);
        assertEquals(new BigDecimal("10000"), result.getPlannedBudget());
        assertEquals(60.0, result.getBudgetUsedPercentage(), 0.001);
        assertEquals(from, result.getPeriodStart());
        assertEquals(from.minusYears(1), result.getPreviousPeriodStart());
    }

    @Test
    void testGetFinanceStatsPreservesMissingValuesAndZero() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 3, 31);
        when(paymentRepository.sumAmountByTenant(TENANT, from, to)).thenReturn(null);
        when(paymentRepository.sumAmountByTenant(TENANT, from.minusYears(1), to.minusYears(1)))
                .thenReturn(0.0);
        when(budgetRepository.findSummaryByTenant(TENANT)).thenReturn(null);
        when(budgetRepository.findTrendsByTenant(TENANT)).thenReturn(Collections.emptyList());

        FinanceStatsDto result = dashboardStatsService.getFinanceStats(TENANT, from, to);

        assertNull(result.getTotalRevenue());
        assertEquals(0, result.getPreviousPeriodRevenue().compareTo(BigDecimal.ZERO));
        assertNull(result.getRevenueChangePercentage());
        assertNull(result.getPlannedBudget());
        assertNull(result.getActualBudget());
        assertNull(result.getBudgetUsedPercentage());
        assertEquals(from, result.getPeriodStart());
        assertEquals(to, result.getPeriodEnd());
        assertEquals(from.minusYears(1), result.getPreviousPeriodStart());
        assertEquals(to.minusYears(1), result.getPreviousPeriodEnd());
    }

    @Test
    void testGetFinanceStatsKeepsRealZeroDistinctFromMissing() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 3, 31);
        when(paymentRepository.sumAmountByTenant(TENANT, from, to)).thenReturn(0.0);
        when(paymentRepository.sumAmountByTenant(TENANT, from.minusYears(1), to.minusYears(1)))
                .thenReturn(0.0);

        BudgetRepository.BudgetSummaryView summary = mock(BudgetRepository.BudgetSummaryView.class);
        when(summary.getPlanned()).thenReturn(BigDecimal.ZERO);
        when(summary.getActual()).thenReturn(BigDecimal.ZERO);
        when(budgetRepository.findSummaryByTenant(TENANT)).thenReturn(summary);
        when(budgetRepository.findTrendsByTenant(TENANT)).thenReturn(Collections.emptyList());

        FinanceStatsDto result = dashboardStatsService.getFinanceStats(TENANT, from, to);

        assertEquals(0, result.getTotalRevenue().compareTo(BigDecimal.ZERO));
        assertEquals(0, result.getPreviousPeriodRevenue().compareTo(BigDecimal.ZERO));
        assertNull(result.getRevenueChangePercentage());
        assertEquals(BigDecimal.ZERO, result.getPlannedBudget());
        assertEquals(BigDecimal.ZERO, result.getActualBudget());
        assertNull(result.getBudgetUsedPercentage());
    }

    @Test
    void getFinanceComparisonUsesTheSelectedExercisePeriodAndCalculatesVariances() {
        int year = 2025;
        LocalDate from = LocalDate.of(2025, 10, 1);
        LocalDate to = LocalDate.of(2025, 10, 31);

        BudgetRepository.FinanceComparisonBudgetView approved =
                mock(BudgetRepository.FinanceComparisonBudgetView.class);
        when(approved.getApprovedAmount()).thenReturn(new BigDecimal("12000"));
        when(approved.getBudgetCount()).thenReturn(2L);
        when(budgetRepository.findApprovedComparisonBudgets(TENANT, year, from, to, "EUR"))
                .thenReturn(approved);

        BudgetLineItemRepository.FinanceComparisonLineItemsView lines =
                mock(BudgetLineItemRepository.FinanceComparisonLineItemsView.class);
        when(lines.getPlannedExpenses()).thenReturn(new BigDecimal("1000"));
        when(lines.getActualExpenses()).thenReturn(new BigDecimal("1250"));
        when(lines.getPlannedRevenue()).thenReturn(new BigDecimal("5000"));
        when(lines.getLineItemCount()).thenReturn(4L);
        when(lines.getPlannedExpenseCount()).thenReturn(1L);
        when(lines.getActualExpenseCount()).thenReturn(1L);
        when(lines.getPlannedRevenueCount()).thenReturn(1L);
        when(budgetLineItemRepository.findApprovedComparisonLineItems(
                TENANT, year, from, to, "EUR",
                eu.isygoit.enums.IEnumLineType.Types.EXPENSE,
                eu.isygoit.enums.IEnumLineType.Types.REVENUE))
                .thenReturn(lines);

        PaymentRepository.FinanceComparisonRevenueView payments =
                mock(PaymentRepository.FinanceComparisonRevenueView.class);
        when(payments.getAmount()).thenReturn(4000.0);
        when(payments.getPaymentCount()).thenReturn(3L);
        when(paymentRepository.findRevenueForComparison(TENANT, from, to)).thenReturn(payments);

        FinanceComparisonDto result = dashboardStatsService.getFinanceComparison(TENANT, year, from, to);

        assertEquals(year, result.getBudgetYear());
        assertEquals(from, result.getPeriodStart());
        assertEquals(to, result.getPeriodEnd());
        assertEquals("EUR", result.getCurrency());
        assertEquals(TENANT, result.getOrganizationalScope());
        assertEquals(new BigDecimal("12000"), result.getApprovedAnnualBudget());
        assertEquals(new BigDecimal("250"), result.getExpenseVariance());
        assertEquals(new BigDecimal("25.00"), result.getExpenseVariancePercentage());
        assertEquals(0, new BigDecimal("-1000").compareTo(result.getRevenueVariance()));
        assertEquals(new BigDecimal("-20.00"), result.getRevenueVariancePercentage());
        assertEquals(2L, result.getApprovedBudgetCount());
        assertEquals(4L, result.getBudgetLineItemCount());
        assertEquals(3L, result.getPaymentCount());
    }

    @Test
    void getFinanceComparisonDoesNotCalculateRelativeVarianceFromAZeroBase() {
        int year = 2025;
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 1, 31);

        BudgetRepository.FinanceComparisonBudgetView approved =
                mock(BudgetRepository.FinanceComparisonBudgetView.class);
        when(approved.getApprovedAmount()).thenReturn(BigDecimal.ZERO);
        when(approved.getBudgetCount()).thenReturn(1L);
        when(budgetRepository.findApprovedComparisonBudgets(TENANT, year, from, to, "EUR"))
                .thenReturn(approved);

        BudgetLineItemRepository.FinanceComparisonLineItemsView lines =
                mock(BudgetLineItemRepository.FinanceComparisonLineItemsView.class);
        when(lines.getPlannedExpenses()).thenReturn(BigDecimal.ZERO);
        when(lines.getActualExpenses()).thenReturn(BigDecimal.ZERO);
        when(lines.getPlannedRevenue()).thenReturn(BigDecimal.ZERO);
        when(lines.getLineItemCount()).thenReturn(2L);
        when(lines.getPlannedExpenseCount()).thenReturn(1L);
        when(lines.getActualExpenseCount()).thenReturn(1L);
        when(lines.getPlannedRevenueCount()).thenReturn(1L);
        when(budgetLineItemRepository.findApprovedComparisonLineItems(
                TENANT, year, from, to, "EUR",
                eu.isygoit.enums.IEnumLineType.Types.EXPENSE,
                eu.isygoit.enums.IEnumLineType.Types.REVENUE))
                .thenReturn(lines);

        PaymentRepository.FinanceComparisonRevenueView payments =
                mock(PaymentRepository.FinanceComparisonRevenueView.class);
        when(payments.getAmount()).thenReturn(0.0);
        when(payments.getPaymentCount()).thenReturn(1L);
        when(paymentRepository.findRevenueForComparison(TENANT, from, to)).thenReturn(payments);

        FinanceComparisonDto result = dashboardStatsService.getFinanceComparison(TENANT, year, from, to);

        assertEquals(0, BigDecimal.ZERO.compareTo(result.getExpenseVariance()));
        assertNull(result.getExpenseVariancePercentage());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRevenueVariance()));
        assertNull(result.getRevenueVariancePercentage());
    }

    @Test
    void getFinanceComparisonLeavesBudgetValuesUnavailableWhenNoApprovedBudgetCoversPeriod() {
        int year = 2025;
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 1, 31);

        BudgetRepository.FinanceComparisonBudgetView approved =
                mock(BudgetRepository.FinanceComparisonBudgetView.class);
        when(approved.getBudgetCount()).thenReturn(0L);
        when(budgetRepository.findApprovedComparisonBudgets(TENANT, year, from, to, "EUR"))
                .thenReturn(approved);

        BudgetLineItemRepository.FinanceComparisonLineItemsView lines =
                mock(BudgetLineItemRepository.FinanceComparisonLineItemsView.class);
        when(lines.getLineItemCount()).thenReturn(0L);
        when(budgetLineItemRepository.findApprovedComparisonLineItems(
                TENANT, year, from, to, "EUR",
                eu.isygoit.enums.IEnumLineType.Types.EXPENSE,
                eu.isygoit.enums.IEnumLineType.Types.REVENUE))
                .thenReturn(lines);

        PaymentRepository.FinanceComparisonRevenueView payments =
                mock(PaymentRepository.FinanceComparisonRevenueView.class);
        when(payments.getPaymentCount()).thenReturn(0L);
        when(paymentRepository.findRevenueForComparison(TENANT, from, to)).thenReturn(payments);

        FinanceComparisonDto result = dashboardStatsService.getFinanceComparison(TENANT, year, from, to);

        assertNull(result.getApprovedAnnualBudget());
        assertNull(result.getPlannedExpenses());
        assertNull(result.getActualExpenses());
        assertNull(result.getPlannedRevenue());
        assertEquals(BigDecimal.ZERO, result.getReceivedRevenue());
        assertNull(result.getExpenseVariance());
        assertEquals(0L, result.getPaymentCount());
    }

    @Test
    void testGetStaffStats() {
        when(staffRepository.countActiveStaff(TENANT)).thenReturn(50L);
        when(teacherRepository.countActiveTeachers(TENANT)).thenReturn(40L);
        when(timeTableSlotRepository.findWorkloadByDepartment(TENANT)).thenReturn(Collections.emptyList());

        StaffStatsDto result = dashboardStatsService.getStaffStats(TENANT);

        assertNotNull(result);
        assertEquals(50L, result.getTotalStaff());
        assertEquals(40L, result.getTotalTeachers());
    }

    @Test
    void testGetOperationsStats() {
        when(projectRepository.countActiveByTenant(TENANT)).thenReturn(5L);
        when(projectRepository.averageProgressByTenant(TENANT)).thenReturn(45.0);
        when(roomRepository.countByTenantAndStatus(TENANT, eu.isygoit.enums.IEnumRoomStatus.Types.AVAILABLE))
                .thenReturn(7L);
        when(roomRepository.countByTenantAndStatus(TENANT, eu.isygoit.enums.IEnumRoomStatus.Types.OCCUPIED))
                .thenReturn(3L);
        LocalDateTime sentAt = LocalDateTime.of(2026, 11, 3, 10, 15);
        Message sentMessage = new Message();
        sentMessage.setSender("STAFF-001");
        sentMessage.setTitle("Planning update");
        sentMessage.setSendDate(sentAt);
        sentMessage.setTargetGroups(List.of("PARENTS"));
        sentMessage.setStatus(IEnumMessageStatus.Types.SENT);
        when(messageRepository.findByTenantAndStatusOrderByRecent(
                TENANT, IEnumMessageStatus.Types.SENT, PageRequest.of(0, 6)))
                .thenReturn(new PageImpl<>(List.of(sentMessage), PageRequest.of(0, 6), 1));

        OperationsStatsDto result = dashboardStatsService.getOperationsStats(TENANT);

        assertNotNull(result);
        assertEquals(5L, result.getActiveProjects());
        assertEquals(45.0, result.getAverageProjectProgress());
        assertEquals(30.0, result.getRoomUtilizationRate(), 0.001);
        assertEquals(1, result.getRecentActivities().size());
        OperationsStatsDto.RecentActivity activity = result.getRecentActivities().get(0);
        assertEquals("STAFF-001", activity.getActor());
        assertEquals("SENT", activity.getAction());
        assertEquals("Planning update", activity.getDescription());
        assertEquals(sentAt, activity.getOccurredAt());
        assertEquals(List.of("PARENTS"), activity.getTargetGroups());
        assertEquals(0, result.getRecentActivitiesPage());
        assertEquals(1, result.getRecentActivitiesTotalPages());
        assertEquals(1, result.getRecentActivitiesTotalElements());
        assertEquals(6, result.getRecentActivitiesPageSize());
    }

    @Test
    void testGetOperationsStatsUsesRequestedActivityPage() {
        PageRequest requestedPage = PageRequest.of(1, 2);
        when(messageRepository.findByTenantAndStatusOrderByRecent(
                TENANT, IEnumMessageStatus.Types.SENT, requestedPage))
                .thenReturn(new PageImpl<>(List.of(), requestedPage, 5));

        OperationsStatsDto result = dashboardStatsService.getOperationsStats(TENANT, 1, 2);

        assertEquals(1, result.getRecentActivitiesPage());
        assertEquals(3, result.getRecentActivitiesTotalPages());
        assertEquals(5, result.getRecentActivitiesTotalElements());
        assertEquals(2, result.getRecentActivitiesPageSize());
        assertThrows(IllegalArgumentException.class,
                () -> dashboardStatsService.getOperationsStats(TENANT, 0,
                        OperationsStatsDto.MAX_RECENT_ACTIVITIES_PAGE_SIZE + 1));
    }

    private EnrollmentRepository.ClassStatusCountView classCount(
            String schoolClass, IEnumEnrollmentStatus.Types status, boolean repeating, long count) {
        EnrollmentRepository.ClassStatusCountView result = mock(EnrollmentRepository.ClassStatusCountView.class);
        when(result.getSchoolClass()).thenReturn(schoolClass);
        when(result.getStatus()).thenReturn(status);
        when(result.getRepeating()).thenReturn(repeating);
        when(result.getCount()).thenReturn(count);
        return result;
    }
}
