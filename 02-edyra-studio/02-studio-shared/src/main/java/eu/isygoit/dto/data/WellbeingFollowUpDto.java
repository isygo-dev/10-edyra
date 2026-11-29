package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WellbeingFollowUpDto extends AuditableDto {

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
