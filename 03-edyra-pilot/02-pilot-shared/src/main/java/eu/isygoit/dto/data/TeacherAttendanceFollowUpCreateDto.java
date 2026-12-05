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
public class TeacherAttendanceFollowUpCreateDto {

    private String studentCode;
    private IEnumAttendanceStatus.Types attendanceStatus;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String responsible;
    private LocalDate dueDate;
}
