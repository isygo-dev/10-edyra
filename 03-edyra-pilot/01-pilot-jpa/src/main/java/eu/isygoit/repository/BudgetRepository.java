package eu.isygoit.repository;

import eu.isygoit.model.Budget;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BudgetRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Budget, Long> {

}