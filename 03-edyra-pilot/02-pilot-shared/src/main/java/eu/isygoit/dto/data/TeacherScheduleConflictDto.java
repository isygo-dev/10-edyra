package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherScheduleConflictDto {

    private String code;
    private boolean blocking;
    private String owner;
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
}
