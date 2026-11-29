package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisciplineStatsDto {
    private long activeIncidents;
    private double incidentFrequency;
    private List<SeverityCount> severityBreakdown;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeverityCount {
        private String severity;
        private long count;
    }
}
