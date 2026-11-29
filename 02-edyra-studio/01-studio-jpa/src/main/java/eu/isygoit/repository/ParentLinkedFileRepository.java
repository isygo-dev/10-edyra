package eu.isygoit.repository;

import eu.isygoit.model.ParentLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface Parent linked file repository.
 */
@Repository
public interface ParentLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<ParentLinkedFile, Long> {
}
