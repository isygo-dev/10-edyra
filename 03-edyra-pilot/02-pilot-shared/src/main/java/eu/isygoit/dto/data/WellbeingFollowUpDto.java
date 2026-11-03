package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpType;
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
public class WellbeingFollowUpDto {

    private Long id;
    private String studentCode;
    private String classCode;
    private IEnumWellbeingFollowUpType.Types type;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer occurrenceCount;
    private String responsible;
    private LocalDate dueDate;
    private IEnumWellbeingFollowUpStatus.Types status;
    private String resolutionNotes;
    private LocalDateTime resolvedAt;
    private List<WellbeingFollowUpActionDto> actions;
}
