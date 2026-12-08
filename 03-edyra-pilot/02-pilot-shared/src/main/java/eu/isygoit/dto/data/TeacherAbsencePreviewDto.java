package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherAbsencePreviewDto {

    private LocalDate dateFrom;
    private LocalDate dateUntil;
    private List<TeacherAbsenceLessonDto> affectedLessons;
}
