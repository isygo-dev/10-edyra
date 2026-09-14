package eu.isygoit.repository;

import eu.isygoit.model.InstitutionLinkedFile;
import eu.isygoit.model.SchoolYearLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface SchoolYear linked file repository.
 */
@Repository
public interface InstitutionLinkedFileRepository extends JpaPagingAndSortingTenantAssignableRepository<InstitutionLinkedFile, Long> {
}
