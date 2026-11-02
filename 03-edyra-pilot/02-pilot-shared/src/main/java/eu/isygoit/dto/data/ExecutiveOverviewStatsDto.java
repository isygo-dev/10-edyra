package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutiveOverviewStatsDto {
    private long totalStudents;
    private long totalTeachers;
    private long totalClasses;
    private long activeIncidents;
    private long pendingTasks;
    /**
     * @deprecated MISSING: Attendance entity not yet implemented in JPA model.
     */
    private Double attendanceRate; 
}
