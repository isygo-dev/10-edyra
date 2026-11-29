package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableConflictDto {

    private String type;
    private Long slotId;
    private Long conflictingSlotId;
    private String resourceCode;
    private String classCode;
    private String conflictingClassCode;
    private String conflictingTimetableCode;
    private String description;
}
