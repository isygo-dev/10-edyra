package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeTablePlanRunDto {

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
