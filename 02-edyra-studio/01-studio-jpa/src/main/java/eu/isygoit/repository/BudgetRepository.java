package eu.isygoit.repository;

import eu.isygoit.model.Budget;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BudgetRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Budget, Long> {

    @Query("SELECT SUM(b.plannedAmount) as planned, SUM(b.actualAmount) as actual FROM Budget b WHERE lower(b.tenant) = lower(coalesce(:tenant, ''))")
    BudgetSummaryView findSummaryByTenant(@Param("tenant") String tenant);

    @Query("SELECT b.budgetYear as year, SUM(b.plannedAmount) as planned, SUM(b.actualAmount) as actual " +
            "FROM Budget b WHERE lower(b.tenant) = lower(coalesce(:tenant, '')) GROUP BY b.budgetYear")
    List<BudgetTrendView> findTrendsByTenant(@Param("tenant") String tenant);

    @Query("SELECT SUM(b.plannedAmount) as approvedAmount, COUNT(b.id) as budgetCount " +
            "FROM Budget b WHERE lower(b.tenant) = lower(coalesce(:tenant, '')) " +
            "AND b.budgetYear = :budgetYear AND b.currency = :currency " +
            "AND b.approvedAt IS NOT NULL AND b.startDate <= :periodStart AND b.endDate >= :periodEnd")
    FinanceComparisonBudgetView findApprovedComparisonBudgets(
            @Param("tenant") String tenant,
            @Param("budgetYear") Integer budgetYear,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd,
            @Param("currency") String currency);

    interface BudgetSummaryView {
        BigDecimal getPlanned();

        BigDecimal getActual();
    }

    interface FinanceComparisonBudgetView {
        BigDecimal getApprovedAmount();

        Long getBudgetCount();
    }

    interface BudgetTrendView {
        Integer getYear();

        BigDecimal getPlanned();

        BigDecimal getActual();
    }
}