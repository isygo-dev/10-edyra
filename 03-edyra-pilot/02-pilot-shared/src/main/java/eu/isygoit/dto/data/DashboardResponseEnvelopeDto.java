package eu.isygoit.dto.data;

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
public class DashboardResponseEnvelopeDto<T> {
    private String period;
    private String periodLabelKey;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDateTime generatedAt;
    private T data;
    private List<String> warnings;
    private List<DashboardKpiDefinitionDto> kpiDefinitions;
}
