package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumTimetableChangeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableChangeHistoryDto {

    private Long id;
    private String timetableCode;
    private Long slotId;
    private IEnumTimetableChangeType.Types changeType;
    private String changedBy;
    private LocalDateTime changedAt;
    private String previousTeacher;
    private String newTeacher;
    private String previousRoom;
    private String newRoom;
    private String details;
}
