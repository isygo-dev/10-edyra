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
public class TeacherAttendanceRosterDto {

    private TeacherLessonDto lesson;
    private LocalDate date;
    private List<TeacherAttendanceStudentDto> students;
    private int markedCount;
    private LocalDateTime savedAt;
    private String recordedBy;
    private boolean savedByCurrentUser;
    private int correctionWindowDays;
    private List<TeacherAttendanceCorrectionRequestDto> correctionRequestsSubmitted;
}
