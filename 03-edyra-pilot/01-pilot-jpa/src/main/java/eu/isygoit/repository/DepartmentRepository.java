package eu.isygoit.repository;

import eu.isygoit.model.Department;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Department, Long> {
}