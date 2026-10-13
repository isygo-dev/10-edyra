package eu.isygoit.repository;

import eu.isygoit.model.Staff;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StaffRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Staff, Long> {
}