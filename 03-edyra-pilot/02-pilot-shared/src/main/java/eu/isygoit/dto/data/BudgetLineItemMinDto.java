package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumLineType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetLineItemMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;

    /**
     * Write-side of the {@code budget} link — business code of the parent
     * {@code Budget} (codifiable).
     */
    private String budget;

    private String name;
    private IEnumLineType.Types type;
    private BigDecimal plannedAmount;
    private BigDecimal actualAmount;
    private Integer position;
}