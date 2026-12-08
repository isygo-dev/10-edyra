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
public class TeacherWeekDto {

    private LocalDate from;
    private LocalDate to;
    private List<TeacherDayDto> days;
    private boolean timetableUpdatePending;
    private LocalDateTime generatedAt;
}
