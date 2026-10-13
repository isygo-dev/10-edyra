package eu.isygoit.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregated institutional KPIs and historical academic trend data.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    /**
     * Number of currently active students.
     */
    private long totalStudents;

    /**
     * Number of currently active teachers.
     */
    private long totalTeachers;

    private long totalClasses;

    private double averageSuccessRate;

    /**
     * Teacher attendance rate (percentage).
     */
    private double attendanceRate;

    /**
     * Enrollments awaiting confirmation or payment.
     */
    private long pendingTasks;

    private double budgetUsedPercentage;

    private long activeIncidents;

    private double averageGrade;
    private long activeEnrollments;
    private long totalSubjects;
    private long activeTimetables;
    private long totalRooms;
    private long totalStaff;
    private long totalResources;
    private long activeProjects;
    private long activeKpis;
    private long activeSurveys;
    private long sentMessages;
    private double complianceRate;
    private BigDecimal plannedBudget;
    private BigDecimal actualBudget;

    @Builder.Default
    private List<PerformanceTrend> performanceTrends = new ArrayList<>();

    @Builder.Default
    private List<BudgetTrend> budgetTrends = new ArrayList<>();

    @Builder.Default
    private List<KpiTarget> kpiTargets = new ArrayList<>();

    @Builder.Default
    private List<EnrollmentStatusCount> enrollmentStatusBreakdown = new ArrayList<>();

    @Builder.Default
    private List<EnrollmentAction> pendingEnrollmentActions = new ArrayList<>();

    @Builder.Default
    private List<RecentActivity> recentActivities = new ArrayList<>();

    @Builder.Default
    private List<StudentLocationCount> studentLocationBreakdown = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceTrend {

        private int year;
        private double averageGrade;
        private double benchmark;
        private double successRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetTrend {

        private int year;
        private BigDecimal plannedAmount;
        private BigDecimal actualAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KpiTarget {

        private String name;
        private String unit;
        private double currentValue;
        private double targetValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrollmentStatusCount {

        private String status;
        private long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrollmentAction {

        private Long enrollmentId;
        private String status;
        private String schoolYear;
        private LocalDate registrationDate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentActivity {

        private String actor;
        private String action;
        private String description;
        private LocalDateTime occurredAt;
        private boolean successful;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudentLocationCount {

        private String city;
        private String postalCode;
        private String country;
        /**
         * Approximate city-centre coordinates; never the student's exact address.
         */
        private Double latitude;
        private Double longitude;
        private long count;
    }
}