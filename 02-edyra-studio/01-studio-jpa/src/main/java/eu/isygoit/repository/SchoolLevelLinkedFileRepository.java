package eu.isygoit.repository;

import eu.isygoit.model.SchoolLevelLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface SchoolLevel linked file repository.
 */
@Repository
public interface SchoolLevelLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolLevelLinkedFile, Long> {
}
