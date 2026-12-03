package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.List;
import java.util.Map;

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
    private Instant startedAt;
    private Instant finishedAt;
    private Progress progress;
    private Double objective;
    private Map<String, Object> metrics;
    private boolean resultAvailable;
    private String profile;
    private String mode;
    private String scenarioId;
    private Long parentRunId;
    /**
     * Parameters submitted with the run (null for old runs): search time, level, unlimited time, reproducible.
     */
    private Integer maxTimeSeconds;
    private Integer generationLevel;
    private Boolean unlimitedTime;
    private Boolean reproducible;
    private List<PlanRunUnplannedTaskDto> unplannedTasks;

    public record Progress(
            String phase,
            int tier,
            int solutions,
            Double objective,
            Double bound,
            Double gap,
            long elapsedMs) {
    }
}
