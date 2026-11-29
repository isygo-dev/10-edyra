package eu.isygoit.repository;

import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface BudgetLineItemRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetLineItem, Long> {

    @Query("SELECT " +
            "SUM(CASE WHEN li.type = :expenseType AND li.dueDate BETWEEN :periodStart AND :periodEnd " +
            "THEN li.plannedAmount ELSE NULL END) as plannedExpenses, " +
            "SUM(CASE WHEN li.type = :expenseType " +
            "AND COALESCE(li.paymentDate, li.incurredDate) BETWEEN :periodStart AND :periodEnd " +
            "THEN li.actualAmount ELSE NULL END) as actualExpenses, " +
            "SUM(CASE WHEN li.type = :revenueType AND li.dueDate BETWEEN :periodStart AND :periodEnd " +
            "THEN li.plannedAmount ELSE NULL END) as plannedRevenue, " +
            "COUNT(CASE WHEN li.dueDate BETWEEN :periodStart AND :periodEnd " +
            "OR COALESCE(li.paymentDate, li.incurredDate) BETWEEN :periodStart AND :periodEnd " +
            "THEN li.id ELSE NULL END) as lineItemCount, " +
            "COUNT(CASE WHEN li.type = :expenseType AND li.dueDate BETWEEN :periodStart AND :periodEnd " +
            "THEN li.id ELSE NULL END) as plannedExpenseCount, " +
            "COUNT(CASE WHEN li.type = :expenseType " +
            "AND COALESCE(li.paymentDate, li.incurredDate) BETWEEN :periodStart AND :periodEnd " +
            "THEN li.id ELSE NULL END) as actualExpenseCount, " +
            "COUNT(CASE WHEN li.type = :revenueType AND li.dueDate BETWEEN :periodStart AND :periodEnd " +
            "THEN li.id ELSE NULL END) as plannedRevenueCount " +
            "FROM BudgetLineItem li JOIN li.budgetRef b " +
            "WHERE lower(li.tenant) = lower(coalesce(:tenant, '')) AND lower(b.tenant) = lower(coalesce(:tenant, '')) " +
            "AND b.budgetYear = :budgetYear AND b.currency = :currency AND b.approvedAt IS NOT NULL " +
            "AND b.startDate <= :periodStart AND b.endDate >= :periodEnd " +
            "AND COALESCE(li.currency, b.currency) = :currency")
    FinanceComparisonLineItemsView findApprovedComparisonLineItems(
            @Param("tenant") String tenant,
            @Param("budgetYear") Integer budgetYear,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd,
            @Param("currency") String currency,
            @Param("expenseType") IEnumLineType.Types expenseType,
            @Param("revenueType") IEnumLineType.Types revenueType);

    interface FinanceComparisonLineItemsView {
        BigDecimal getPlannedExpenses();

        BigDecimal getActualExpenses();

        BigDecimal getPlannedRevenue();

        Long getLineItemCount();

        Long getPlannedExpenseCount();

        Long getActualExpenseCount();

        Long getPlannedRevenueCount();
    }
}