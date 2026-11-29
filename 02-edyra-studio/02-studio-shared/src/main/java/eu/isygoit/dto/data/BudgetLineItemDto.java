package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumBudgetLineCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetLineItemDto extends BudgetLineItemMinDto {

    private IEnumBudgetLineCategory.Types category;
    private String currency;

    private LocalDate dueDate;
    private LocalDate incurredDate;
    private LocalDate paymentDate;

    private Long assignedToId;
    private Long resourceId;

    private String notes;
    private List<BudgetLineLinkedFileDto> additionalFiles;
}