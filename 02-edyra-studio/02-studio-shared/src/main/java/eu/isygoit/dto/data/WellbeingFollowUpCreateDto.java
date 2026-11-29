package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumWellbeingFollowUpType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WellbeingFollowUpCreateDto {

    private String studentCode;
    private String classCode;
    private IEnumWellbeingFollowUpType.Types type;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private Integer occurrenceCount;
    private String responsible;
    private LocalDate dueDate;
}
