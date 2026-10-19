package eu.isygoit.repository;

import eu.isygoit.model.DepartmentLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentLinkedFileRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<DepartmentLinkedFile, Long> {
}