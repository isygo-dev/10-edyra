package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumLineType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetLineItemDto {

    private Long id;
    private Long budgetId;
    private String code;
    private String name;
    private String category;
    private IEnumLineType.Types type;
    private Double plannedAmount;
    private Double actualAmount;
    private LocalDate dueDate;
    private String assignedTo;
    private String notes;
}