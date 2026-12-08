package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAttendanceEntryDto {

    private String studentCode;
    private IEnumAttendanceStatus.Types status;
    private LocalTime arrivalTime;
    private String reason;
}
