package eu.isygoit.repository;

import eu.isygoit.model.BudgetAllocationLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface BudgetAllocation linked file repository.
 */
@Repository
public interface BudgetAllocationLinkedFileRepository extends JpaPagingAndSortingTenantAssignableRepository<BudgetAllocationLinkedFile, Long> {
}
