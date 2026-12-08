package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherSubjectAttendanceTrendDto {

    private String subjectCode;
    private String subjectName;
    private int presentCount;
    private int absenceCount;
    private int lateCount;
    private int excusedCount;
}
