package eu.isygoit.repository;

import eu.isygoit.model.MessageLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

/**
 * The interface Message linked file repository.
 */
@Repository
public interface MessageLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<MessageLinkedFile, Long> {
}
