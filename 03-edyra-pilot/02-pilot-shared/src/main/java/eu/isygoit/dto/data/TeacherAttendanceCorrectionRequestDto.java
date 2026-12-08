package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAttendanceCorrectionRequestDto {

    private Long id;
    private String studentCode;
    private String classCode;
    private Long slotId;
    private LocalDate attendanceDate;
    private IEnumAttendanceStatus.Types fromStatus;
    private IEnumAttendanceStatus.Types toStatus;
    private LocalTime fromArrivalTime;
    private LocalTime toArrivalTime;
    private String requestState;
    private String requestedBy;
    private LocalDateTime requestedAt;
    private String reason;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String reviewReason;
}
