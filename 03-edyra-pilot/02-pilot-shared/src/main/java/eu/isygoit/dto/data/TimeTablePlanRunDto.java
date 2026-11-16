package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimeTablePlanRunDto extends AuditableDto {

    private Long id;
    private String schoolYear;
    private String clientRef;
    private Long planJobId;
    private String status;
    private String resultStatus;
    private String message;
    private Integer generatedTimetableCount;
    private Instant appliedAt;
}
