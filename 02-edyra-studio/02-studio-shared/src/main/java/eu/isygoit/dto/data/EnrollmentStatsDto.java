package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentStatsDto {
    /**
     * Share of applications in the selected registration-date window that have reached confirmation/payment.
     */
    private Double yield;
    /**
     * Reserved for a true year-over-year cohort retention calculation; null until a cohort baseline is available.
     */
    private Double retentionRate;
    private long totalApplications;
    private long confirmedEnrollments;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate previousPeriodStart;
    private LocalDate previousPeriodEnd;
    private Double previousPeriodYield;
    private Double yieldChangePoints;
    private List<StatusCount> statusBreakdown;
    private List<LevelCount> enrollmentByLevel;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusCount {
        private String status;
        private long count;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LevelCount {
        private String level;
        private long count;
    }
}
