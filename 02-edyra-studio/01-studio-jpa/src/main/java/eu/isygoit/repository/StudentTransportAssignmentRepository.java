package eu.isygoit.repository;

import eu.isygoit.model.StudentTransportAssignment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentTransportAssignmentRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<StudentTransportAssignment, Long> {
}
