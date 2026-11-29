package eu.isygoit.repository;

import eu.isygoit.model.ServiceLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceLinkedFileRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<ServiceLinkedFile, Long> {
}