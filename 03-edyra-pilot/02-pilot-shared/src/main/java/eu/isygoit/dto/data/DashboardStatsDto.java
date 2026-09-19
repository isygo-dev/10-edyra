package eu.isygoit.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for dashboard statistics.
 * Contains aggregated key performance indicators for the institution.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    /**
     * Total number of students currently enrolled.
     */
    private long totalStudents;

    /**
     * Total number of teachers employed.
     */
    private long totalTeachers;

    /**
     * Total number of active classes.
     */
    private long totalClasses;

    /**
     * Average success rate (percentage).
     */
    private double averageSuccessRate;

    /**
     * Average attendance rate (percentage).
     */
    private double attendanceRate;

    /**
     * Number of pending tasks.
     */
    private long pendingTasks;

    /**
     * Budget used (percentage of total budget).
     */
    private double budgetUsedPercentage;

    /**
     * Number of active incidents.
     */
    private long activeIncidents;
}