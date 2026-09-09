package eu.isygoit.repository;

import eu.isygoit.model.SchoolYearLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface SchoolYear linked file repository.
 */
@Repository
public interface SchoolYearLinkedFileRepository extends JpaPagingAndSortingTenantAssignableRepository<SchoolYearLinkedFile, Long> {
}
