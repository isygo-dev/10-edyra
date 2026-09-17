package eu.isygoit.repository;

import eu.isygoit.model.StudentLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface Student linked file repository.
 */
@Repository
public interface StudentLinkedFileRepository extends JpaPagingAndSortingTenantAssignableRepository<StudentLinkedFile, Long> {
}
