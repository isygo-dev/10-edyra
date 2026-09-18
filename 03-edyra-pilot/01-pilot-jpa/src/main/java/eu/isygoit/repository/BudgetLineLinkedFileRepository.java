package eu.isygoit.repository;

import eu.isygoit.model.BudgetLineLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface AcademicPeriod linked file repository.
 */
@Repository
public interface BudgetLineLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<BudgetLineLinkedFile, Long> {
}
