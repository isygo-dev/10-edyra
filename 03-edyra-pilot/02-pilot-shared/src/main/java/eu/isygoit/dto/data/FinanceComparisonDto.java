package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinanceComparisonDto {
    private Integer budgetYear;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private String currency;
    private String organizationalScope;

    private BigDecimal approvedAnnualBudget;
    private BigDecimal plannedExpenses;
    private BigDecimal actualExpenses;
    private BigDecimal expenseVariance;
    private BigDecimal expenseVariancePercentage;
    private BigDecimal plannedRevenue;
    private BigDecimal receivedRevenue;
    private BigDecimal revenueVariance;
    private BigDecimal revenueVariancePercentage;

    private Long approvedBudgetCount;
    private Long budgetLineItemCount;
    private Long paymentCount;
}
