package eu.isygoit.repository;

import eu.isygoit.model.BudgetAllocation;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BudgetAllocationRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetAllocation, Long> {

}