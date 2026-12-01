package eu.isygoit.dto.data;

import java.util.List;

/**
 * An unassigned Plan task, with stable identifiers that the Pilot can map to school entities and localize.
 */
public record PlanRunUnplannedTaskDto(
        String taskId,
        String reasonCode,
        String reason,
        String suggestion,
        long forgonePrize,
        List<String> related) {

    public PlanRunUnplannedTaskDto {
        related = related == null ? List.of() : List.copyOf(related);
    }
}
