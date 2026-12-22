package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumEventCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Summary of a calendar event owned by the teacher.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherEventDto {

    private String code;
    private String title;
    private IEnumEventCategory.Types category;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean allDay;
    private String location;
    private String classCode;
    private String roomCode;
    /**
     * True for a recurring event: only its own occurrence is listed, later ones are not expanded.
     */
    private boolean recurring;
}
