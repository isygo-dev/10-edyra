package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAttendanceChangeDto {

    private IEnumAttendanceStatus.Types fromStatus;
    private IEnumAttendanceStatus.Types toStatus;
    private LocalTime fromArrivalTime;
    private LocalTime toArrivalTime;
    private String changedBy;
    private LocalDateTime changedAt;
    private String reason;
}
