package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumTeacherAbsenceCategory;
import eu.isygoit.enums.IEnumTeacherAbsenceStatus;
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
public class TeacherAbsenceRequestDto {

    private Long id;
    private String teacherCode;
    private LocalDate dateFrom;
    private LocalDate dateUntil;
    private IEnumTeacherAbsenceCategory.Types category;
    private String note;
    private String coverWork;
    private IEnumTeacherAbsenceStatus.Types status;
    private LocalDateTime requestedAt;
    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private String reviewComment;
    private List<TeacherAbsenceLessonDto> affectedLessons;
}
