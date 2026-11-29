package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceStatsDto {
    private Double studentAttendanceRate;
    /**
     * Teacher attendance is not tracked by the current JPA model.
     */
    private Double teacherAttendanceRate;
    private String warning;
}
