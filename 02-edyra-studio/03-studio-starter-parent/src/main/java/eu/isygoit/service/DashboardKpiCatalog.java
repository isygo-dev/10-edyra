package eu.isygoit.service;

import eu.isygoit.dto.data.DashboardKpiDefinitionDto;

import java.util.List;

public final class DashboardKpiCatalog {

    private static final String PENDING_VALIDATION = "edyra.studio.dashboard.kpi.validation.pending";

    private DashboardKpiCatalog() {
    }

    public static List<DashboardKpiDefinitionDto> executiveOverview() {
        return List.of(
                definition("edyra.studio.stats.total.students", "COUNT(Student where status=ACTIVE)",
                        "tenant=current; status=ACTIVE", "status != ACTIVE",
                        "count", "management", "StudentRepository.countActiveStudents", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.total.teachers", "COUNT(Teacher where status=ACTIVE)",
                        "tenant=current; staff.status=ACTIVE", "staff.status != ACTIVE",
                        "count", "management", "TeacherRepository.countActiveTeachers", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.total.classes", "COUNT(SchoolClass where status=ACTIVE)",
                        "tenant=current; status=ACTIVE", "status != ACTIVE",
                        "count", "management", "SchoolClassRepository.countActiveByTenant", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.attention.incidents", "COUNT(Incident where status != RESOLVED)",
                        "tenant=current; status != RESOLVED", "status = RESOLVED or NULL",
                        "count", "student_life", "IncidentRepository.countActiveIncidents", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.attention.enrollments",
                        "COUNT(status in PROMISE, PRE_ENROLLED, WAITING_LIST)",
                        "tenant=current", "status not in PROMISE, PRE_ENROLLED, WAITING_LIST",
                        "count", "admissions", "EnrollmentRepository.countByStatus", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.attendance.rate",
                        "100 * COUNT(status in PRESENT,LATE) / COUNT(status != EXCUSED)",
                        "tenant=current; attendanceDate in [today-29d, today]",
                        "EXCUSED and null-status records; only PRESENT and LATE records count in the numerator",
                        "percent", "student_life",
                        "StudentAttendanceRepository.countPresentByTenantAndDateRange / countByTenantAndDateRange",
                        "PERIOD", "last30days")
        );
    }

    public static List<DashboardKpiDefinitionDto> academic() {
        return List.of(
                definition("edyra.studio.stats.enrollments", "SUM(enrollment count where status in CONFIRMED, PARTIALLY_PAID, PAID)",
                        "tenant=current", "status not in CONFIRMED, PARTIALLY_PAID, PAID",
                        "count", "admissions", "EnrollmentRepository.countByStatus", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.total.subjects", "COUNT(Subject)",
                        "tenant=current", "none",
                        "count", "academic", "SubjectRepository.countByTenant", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.rooms", "COUNT(Room)",
                        "tenant=current", "none",
                        "count", "operations", "RoomRepository.countByTenant", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.timetables", "COUNT(TimeTable where status=ACTIVE)",
                        "tenant=current; status=ACTIVE", "status != ACTIVE",
                        "count", "academic", "TimeTableRepository.countActiveByTenant", "SNAPSHOT", "snapshot")
        );
    }

    public static List<DashboardKpiDefinitionDto> enrollment() {
        return List.of(
                definition("edyra.studio.dashboard.enrollment.mix.title", "COUNT(Enrollment) GROUP BY status",
                        "tenant=current; registrationDate in selectedRange", "none",
                        "count", "admissions", "EnrollmentRepository.countByStatusAndRegistrationDate",
                        "PERIOD", "selectedRegistrationRange"),
                definition("edyra.studio.dashboard.enrollment.conversion",
                        "100 x (confirmed + partially paid + paid enrollments) / all enrollments",
                        "tenant=current; registrationDate in selectedRange",
                        "denominator=statuses all; numerator=status in CONFIRMED, PARTIALLY_PAID, PAID",
                        "percent", "admissions", "DashboardStatsService.summarizeEnrollments",
                        "PERIOD", "selectedRegistrationRange"),
                definition("edyra.studio.dashboard.enrollment.levels", "COUNT(DISTINCT Enrollment) GROUP BY schoolLevel",
                        "tenant=current; registrationDate in selectedRange; joined schoolLevel",
                        "missing Enrollment -> Assignment -> SchoolClass join",
                        "count", "academic", "EnrollmentRepository.countByLevelAndRegistrationDate",
                        "PERIOD", "selectedRegistrationRange"),
                definition("edyra.studio.dashboard.enrollment.change",
                        "yield(currentRange) - yield(sameRange(previousYear))",
                        "registrationDate in currentRange and sameRange(previousYear)",
                        "either period has no denominator",
                        "percentagePoints", "admissions", "DashboardStatsService.getEnrollmentStats",
                        "PERIOD", "samePeriodPreviousYear")
        );
    }

    public static List<DashboardKpiDefinitionDto> finance() {
        return List.of(
                definition("edyra.studio.stats.revenue", "SUM(Payment.amount)",
                        "tenant=current; paymentDate in selectedRange",
                        "none; payment status is not filtered",
                        "currencyEur", "finance", "PaymentRepository.sumAmountByTenant",
                        "PERIOD", "selectedPaymentRange"),
                definition("edyra.studio.stats.revenue.change",
                        "100 x (current-period revenue - prior-period revenue) / prior-period revenue",
                        "paymentDate in currentRange and sameRange(previousYear)",
                        "currentSum is NULL or previousSum is NULL or previousSum=0",
                        "percent", "finance", "DashboardStatsService.getFinanceStats",
                        "PERIOD", "samePeriodPreviousYear"),
                definition("edyra.studio.stats.budget", "100 x total actual budget / total planned budget",
                        "tenant=current; budgetYear=all",
                        "actual is NULL or planned is NULL or planned <= 0",
                        "percent", "finance", "BudgetRepository.findSummaryByTenant",
                        "PERIOD", "allRecordedBudgetYears"),
                definition("edyra.studio.stats.actual.budget", "SUM(Budget.actual)",
                        "tenant=current; budgetYear=all", "actual is NULL",
                        "currencyEur", "finance", "BudgetRepository.findSummaryByTenant",
                        "PERIOD", "allRecordedBudgetYears"),
                definition("edyra.studio.stats.budget.planned", "SUM(Budget.planned)",
                        "tenant=current; budgetYear=all", "planned is NULL",
                        "currencyEur", "finance", "BudgetRepository.findSummaryByTenant",
                        "PERIOD", "allRecordedBudgetYears"),
                definition("edyra.studio.stats.budget.trend.title",
                        "SUM(plannedAmount, actualAmount) GROUP BY budgetYear",
                        "tenant=current; GROUP BY budgetYear",
                        "planned or actual is NULL; NULL remains unavailable",
                        "currencyEur", "finance", "BudgetRepository.findTrendsByTenant",
                        "PERIOD", "budgetYear")
        );
    }

    public static List<DashboardKpiDefinitionDto> financeComparison() {
        return List.of(
                definition("budget.comparison.approved.annual", "SUM(Budget.plannedAmount)",
                        "tenant=current; budgetYear=selected; currency=EUR; approvedAt is not NULL; budget dates cover selected period",
                        "no approved budget matches the selected exercise, currency, and period",
                        "currencyEur", "finance", "BudgetRepository.findApprovedComparisonBudgets",
                        "FISCAL_YEAR", "selectedBudgetYear"),
                definition("budget.comparison.expenses.planned",
                        "SUM(BudgetLineItem.plannedAmount where type=EXPENSE and dueDate in selectedPeriod)",
                        "approved budget scope; currency=EUR; tenant=current",
                        "no matching line item or amount is missing",
                        "currencyEur", "finance", "BudgetLineItemRepository.findApprovedComparisonLineItems",
                        "PERIOD", "selectedRange"),
                definition("budget.comparison.expenses.actual",
                        "SUM(BudgetLineItem.actualAmount where type=EXPENSE and paymentDate, otherwise incurredDate, is in selectedPeriod)",
                        "approved budget scope; currency=EUR; tenant=current",
                        "no matching line item or amount is missing",
                        "currencyEur", "finance", "BudgetLineItemRepository.findApprovedComparisonLineItems",
                        "PERIOD", "selectedRange"),
                definition("budget.comparison.revenue.received", "SUM(Payment.amount)",
                        "tenant=current; paymentDate in selectedPeriod",
                        "payment count is zero or amount is missing; currency is the application default EUR",
                        "currencyEur", "finance", "PaymentRepository.findRevenueForComparison",
                        "PERIOD", "selectedRange"),
                definition("budget.comparison.variance",
                        "absolute = actual or received - planned; relative = absolute / planned x 100",
                        "both amounts use the selected period, exercise, tenant, and currency",
                        "relative variance is not calculable when the planned amount is zero or unavailable",
                        "currencyEur", "finance", "DashboardStatsService.getFinanceComparison",
                        "PERIOD", "selectedRange")
        );
    }

    public static List<DashboardKpiDefinitionDto> staff() {
        return List.of(definition("edyra.studio.stats.staff", "COUNT(Staff where status=ACTIVE)",
                "tenant=current; status=ACTIVE", "status != ACTIVE",
                "count", "management", "StaffRepository.countActiveStaff", "SNAPSHOT", "snapshot"));
    }

    public static List<DashboardKpiDefinitionDto> operations() {
        return List.of(
                definition("edyra.studio.stats.room.utilization", "100 x occupied rooms / (available rooms + occupied rooms)",
                        "tenant=current; status in AVAILABLE, OCCUPIED",
                        "status not in AVAILABLE, OCCUPIED",
                        "percent", "operations", "RoomRepository.countByTenantAndStatus", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.projects", "COUNT(active projects)",
                        "tenant=current; status=IN_PROGRESS", "status != IN_PROGRESS",
                        "count", "management", "ProjectRepository.countActiveByTenant", "SNAPSHOT", "snapshot"),
                definition("edyra.studio.stats.projects.progress",
                        "AVG(Project.progress) WHERE status=IN_PROGRESS",
                        "tenant=current; status=IN_PROGRESS; progress is not NULL",
                        "status != IN_PROGRESS or progress is NULL",
                        "percent", "management", "ProjectRepository.averageProgressByTenant",
                        "SNAPSHOT", "snapshot")
        );
    }

    public static List<DashboardKpiDefinitionDto> geography(String entityLabelKey,
                                                            String ownerKey,
                                                            String source,
                                                            String population,
                                                            String exclusions) {
        return List.of(definition(entityLabelKey, "COUNT(entity) grouped by city, postal code and country",
                population, exclusions,
                "count", ownerKey, source, "SNAPSHOT", "snapshot"));
    }

    private static DashboardKpiDefinitionDto definition(String metricLabelKey,
                                                        String formula,
                                                        String population,
                                                        String exclusions,
                                                        String unitKey,
                                                        String owner,
                                                        String source,
                                                        String measurementType,
                                                        String periodRule) {
        return DashboardKpiDefinitionDto.builder()
                .metricLabelKey(metricLabelKey)
                .formula(formula)
                .population(population)
                .exclusions(exclusions)
                .unitKey("edyra.studio.dashboard.kpi.unit." + unitKey)
                .ownerKey("edyra.studio.dashboard.kpi.owner." + owner)
                .source(source)
                .measurementType(measurementType)
                .periodRuleKey("edyra.studio.dashboard.kpi.period." + periodRule)
                .validationStatusKey(PENDING_VALIDATION)
                .build();
    }
}
