package eu.isygoit.repository;

import eu.isygoit.model.Budget;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BudgetRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Budget, Long> {

    @Query("SELECT SUM(b.plannedAmount) as planned, SUM(b.actualAmount) as actual FROM Budget b WHERE lower(b.tenant) = lower(:tenant)")
    BudgetSummaryView findSummaryByTenant(@Param("tenant") String tenant);

    @Query("SELECT b.budgetYear as year, SUM(b.plannedAmount) as planned, SUM(b.actualAmount) as actual " +
            "FROM Budget b WHERE lower(b.tenant) = lower(:tenant) GROUP BY b.budgetYear")
    List<BudgetTrendView> findTrendsByTenant(@Param("tenant") String tenant);

    interface BudgetSummaryView {
        BigDecimal getPlanned();
        BigDecimal getActual();
    }

    interface BudgetTrendView {
        Integer getYear();
        BigDecimal getPlanned();
        BigDecimal getActual();
    }
}