package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherStudentAttendanceTrendDto {

    private String studentCode;
    private String firstName;
    private String lastName;
    private int presentCount;
    private int absenceCount;
    private int lateCount;
    private int excusedCount;
    private List<TeacherSubjectAttendanceTrendDto> subjects;
}
