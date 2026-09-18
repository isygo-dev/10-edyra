package eu.isygoit.repository;

import eu.isygoit.model.InstitutionLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface SchoolYear linked file repository.
 */
@Repository
public interface InstitutionLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<InstitutionLinkedFile, Long> {
}
