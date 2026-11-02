package eu.isygoit.repository;

import eu.isygoit.model.StudentHealthEvent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentHealthEventRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StudentHealthEvent, Long> {
}
