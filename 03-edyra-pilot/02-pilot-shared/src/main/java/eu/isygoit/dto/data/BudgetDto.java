package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetDto {
    private Long id;
    private String code;
    private String name;
    private String description;
    private BudgetCategory category;
    private BudgetStatus status;
    private String budgetYear;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double plannedAmount;
    private Double actualAmount;
    private String department;
    private String responsible;
    private String accountCode;
    private String notes;
    private Long projectId;
    private String projectName;

    private List<BudgetLineItemDto> lineItems;

    // Derived fields (computed)
    private Double variance;
    private Double executionRate;

    public enum BudgetCategory {
        FONCTIONNEMENT, ENSEIGNEMENT, INFORMATIQUE, MAINTENANCE,
        TRANSPORT, RESTAURATION, INVESTISSEMENT, SALAIRES,
        FORMATION, EVENEMENTIEL, AUTRE
    }

    public enum BudgetStatus {
        DRAFT, PLANNED, ACTIVE, CLOSED, ARCHIVED
    }
}