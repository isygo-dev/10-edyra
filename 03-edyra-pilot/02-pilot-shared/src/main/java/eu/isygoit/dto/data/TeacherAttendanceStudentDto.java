package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAttendanceStudentDto {

    private Long studentId;
    private String studentCode;
    private String firstName;
    private String lastName;
    private boolean supportFlag;
    private IEnumAttendanceStatus.Types status;
    private LocalTime arrivalTime;
    private List<TeacherAttendanceChangeDto> history;
}
