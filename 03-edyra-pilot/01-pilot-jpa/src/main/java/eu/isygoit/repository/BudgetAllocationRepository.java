package eu.isygoit.repository;

import eu.isygoit.enums.IEnumAllocationType;
import eu.isygoit.model.Budget;
import eu.isygoit.model.BudgetAllocation;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface BudgetAllocationRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetAllocation, Long> {

    List<BudgetAllocation> findByTenantAndBudget(String tenant, Budget budget);

    List<BudgetAllocation> findByTenantAndTargetId(String tenant, String targetId);

    List<BudgetAllocation> findByTenantAndAllocationType(String tenant, IEnumAllocationType.Types allocationType);

    @Modifying
    @Transactional
    void deleteByBudgetId(@Param("budgetId") Long budgetId);
}