package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAttendanceTrendDto {

    private String classCode;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String source;
    private LocalDateTime generatedAt;
    private List<TeacherStudentAttendanceTrendDto> students;
    private List<RepeatedAttendanceAlertDto> repeatedAlerts;
}
