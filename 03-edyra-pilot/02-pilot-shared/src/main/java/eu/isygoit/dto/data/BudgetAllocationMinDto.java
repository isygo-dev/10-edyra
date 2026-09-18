package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import eu.isygoit.enums.IEnumAllocationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetAllocationMinDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;

    /**
     * Write-side of the {@code budget} link — business code of the parent
     * {@code Budget} (codifiable).
     */
    private String budget;

    private IEnumAllocationType.Types allocationType;

    /**
     * FK vers la cible (classe, niveau, filière, service, projet…).
     */
    private Long targetId;

    private BigDecimal allocatedAmount;
    private BigDecimal percentage;
}