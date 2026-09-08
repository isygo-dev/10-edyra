package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumAllocationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetAllocationDto {

    private Long budgetId;
    private IEnumAllocationType.Types allocationType;          // "STUDENT" or "CLASS"
    private String targetId;
    private String targetName;
    private Double allocatedAmount;
    private Double percentage;
}