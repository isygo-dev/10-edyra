package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherCoverRosterDto {

    private Long slotId;
    private LocalDate date;
    private String classCode;
    private String className;
    private String subjectName;
    private String roomName;
    private LocalTime startTime;
    private LocalTime endTime;
    private List<StudentLookupDto> students;
}
