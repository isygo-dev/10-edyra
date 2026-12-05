package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumEventCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherScheduleConflictRequestDto {

    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private IEnumEventCategory.Types category;
    private String classCode;
    private String roomCode;
}
