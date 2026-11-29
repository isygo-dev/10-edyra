package eu.isygoit.repository;

import eu.isygoit.model.BudgetAllocationLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface BudgetAllocation linked file repository.
 */
@Repository
public interface BudgetAllocationLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetAllocationLinkedFile, Long> {
}
