package eu.isygoit.repository;

import eu.isygoit.model.BudgetLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface AcademicPeriod linked file repository.
 */
@Repository
public interface BudgetLinkedFileRepository extends JpaPagingAndSortingTenantAssignableRepository<BudgetLinkedFile, Long> {
}
