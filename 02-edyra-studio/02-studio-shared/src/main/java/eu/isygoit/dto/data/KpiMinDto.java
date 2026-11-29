package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumEnabledBinaryStatus;
import eu.isygoit.enums.IEnumKpiCategory;
import eu.isygoit.enums.IEnumKpiType;
import eu.isygoit.enums.IEnumKpiWidgetType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class KpiMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String tenant;
    private String name;
    private IEnumEnabledBinaryStatus.Types status;

    private IEnumKpiCategory.Types category;
    private IEnumKpiType.Types type;
    private String unit;
    private Double currentValue;
    private Double targetValue;
    private IEnumKpiWidgetType.Types widgetType;
}
