package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcademicStatsDto {
    /**
     * Null until the application has a grade/result data source.
     */
    private Double averageGrade;
    /**
     * Null until the application has a grade/result data source.
     */
    private Double successRate;
    private long activeEnrollments;
    private long totalSubjects;
    private long totalRooms;
    private long activeTimetables;
}
