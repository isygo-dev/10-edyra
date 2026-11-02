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
    /**
     * @deprecated MISSING: No Student Attendance entity in JPA model.
     */
    private Double studentAttendanceRate;
    /**
     * @deprecated MISSING: No Teacher Attendance entity in JPA model.
     */
    private Double teacherAttendanceRate;
    private String warning;
}
