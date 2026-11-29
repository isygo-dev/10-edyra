package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepeatedAttendanceAlertDto {

    private String studentCode;
    private String classCode;
    private IEnumAttendanceStatus.Types attendanceStatus;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer occurrenceCount;
    private Integer repeatThreshold;
    private Integer escalationThreshold;
    private boolean repeated;
    private boolean escalated;
}
