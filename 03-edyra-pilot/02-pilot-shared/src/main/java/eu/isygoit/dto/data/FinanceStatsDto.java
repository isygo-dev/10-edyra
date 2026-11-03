package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinanceStatsDto {
    private BigDecimal totalRevenue;
    private BigDecimal previousPeriodRevenue;
    private Double revenueChangePercentage;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate previousPeriodStart;
    private LocalDate previousPeriodEnd;
    private BigDecimal plannedBudget;
    private BigDecimal actualBudget;
    private Double budgetUsedPercentage;
    private List<BudgetTrend> budgetTrends;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetTrend {
        private int year;
        private BigDecimal plannedAmount;
        private BigDecimal actualAmount;
    }
}
