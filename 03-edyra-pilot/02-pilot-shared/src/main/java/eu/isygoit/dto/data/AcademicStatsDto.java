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
     * @deprecated MISSING: No Grade/Result entity in JPA model.
     */
    private Double averageGrade;
    /**
     * @deprecated MISSING: No SuccessRate calculation source in JPA model.
     */
    private Double successRate;
    private long totalSubjects;
    private long totalRooms;
    private long activeTimetables;
}
