package eu.isygoit.repository;

import eu.isygoit.enums.IEnumStaffRole;
import eu.isygoit.enums.IEnumStaffStatus;
import eu.isygoit.model.Staff;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Staff, Long> {

    List<Staff> findByTenantAndStatus(String tenant, IEnumStaffStatus.Types status);

    List<Staff> findByTenantAndRole(String tenant, IEnumStaffRole.Types role);
}