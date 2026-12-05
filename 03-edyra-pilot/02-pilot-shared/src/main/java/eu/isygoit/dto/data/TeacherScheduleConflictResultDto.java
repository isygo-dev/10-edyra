package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherScheduleConflictResultDto {

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private int existingDailyAssessments;
    private Integer maxDailyAssessments;
    private boolean canProceed;
    private boolean noConflicts;
    @Builder.Default
    private List<TeacherScheduleConflictDto> conflicts = new ArrayList<>();
}
