package eu.isygoit.repository;

import eu.isygoit.model.StaffLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface Staff linked file repository.
 */
@Repository
public interface StaffLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StaffLinkedFile, Long> {
}
