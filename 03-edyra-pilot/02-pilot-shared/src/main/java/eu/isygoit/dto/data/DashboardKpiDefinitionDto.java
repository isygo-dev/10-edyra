package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardKpiDefinitionDto {
    private String metricLabelKey;
    private String formula;
    private String population;
    private String exclusions;
    private String unitKey;
    private String ownerKey;
    private String source;
    private String measurementType;
    private String periodRuleKey;
    private String validationStatusKey;
}
