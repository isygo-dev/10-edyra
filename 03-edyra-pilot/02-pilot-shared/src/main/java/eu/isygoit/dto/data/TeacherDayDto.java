package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A teacher's lessons for one day (earliest first). When the day has none, {@link #nextTeachingDate} says when
 * teaching resumes (looked up to two weeks ahead; {@code null} when nothing is found).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDayDto {

    private LocalDate date;
    private List<TeacherLessonDto> lessons;
    private List<TeacherBreakDto> breaks;
    private LocalDate nextTeachingDate;
    private boolean timetableUpdatePending;
    private LocalDateTime generatedAt;
}
