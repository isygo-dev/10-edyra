package eu.isygoit.repository;

import eu.isygoit.enums.IEnumBudgetStatus;
import eu.isygoit.model.Budget;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BudgetRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Budget, Long> {

}