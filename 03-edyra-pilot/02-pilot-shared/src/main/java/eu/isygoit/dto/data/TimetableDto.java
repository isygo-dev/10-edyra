package eu.isygoit.dto.data;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableDto extends TimetableMinDto {

    /**
     * Read-only, resolved display name of the school class.
     */
    private String schoolClassName;

    private Long planningRunId;

    private String scenarioId;

    private Map<String, Object> qualityJson;

    @Builder.Default
    private List<TimetableSlotDto> slots = new ArrayList<>();
}