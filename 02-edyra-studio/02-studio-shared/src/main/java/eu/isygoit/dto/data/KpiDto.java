package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiWidgetType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class KpiDto extends KpiMinDto {

    private String description;
    private String formula;
    private String population;
    private String exclusions;
    private String definitionOwner;
    private String definitionSource;
    private double alertThreshold;
    private IEnumKpiFrequency.Types calculationFrequency;
    private LocalDateTime lastCalculated;
    private IEnumKpiWidgetType.Types widgetType;
}