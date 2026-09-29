package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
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
    private String name;
    private String category;
    private String unit;
    private double currentValue;
    private double targetValue;
    private String status;
    private boolean active;
}
