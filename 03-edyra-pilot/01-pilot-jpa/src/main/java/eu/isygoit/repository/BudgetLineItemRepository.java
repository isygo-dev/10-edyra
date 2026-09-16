package eu.isygoit.repository;

import eu.isygoit.enums.IEnumLineType;
import eu.isygoit.model.Budget;
import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface BudgetLineItemRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetLineItem, Long> {

    List<BudgetLineItem> findByTenantAndBudgetOrderByName(String tenant, Budget budget);

    List<BudgetLineItem> findByTenantAndBudgetAndType(String tenant, Budget budget, IEnumLineType.Types type);

    @Modifying
    @Transactional
    void deleteByBudgetId(@Param("budgetId") Long budgetId);
}