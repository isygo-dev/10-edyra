package eu.isygoit.repository;

import eu.isygoit.model.AcademicPeriodLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface AcademicPeriod linked file repository.
 */
@Repository
public interface AcademicPeriodLinkedFileRepository extends JpaPagingAndSortingTenantAssignableRepository<AcademicPeriodLinkedFile, Long> {
}
