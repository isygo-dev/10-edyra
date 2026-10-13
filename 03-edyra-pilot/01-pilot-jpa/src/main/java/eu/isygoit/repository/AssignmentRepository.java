package eu.isygoit.repository;

import eu.isygoit.model.Assignment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssignmentRepository extends JpaPagingAndSortingTenantAssignableRepository<Assignment, Long> {

}