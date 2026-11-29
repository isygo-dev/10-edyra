package eu.isygoit.repository;

import eu.isygoit.model.Service;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Service, Long> {

    List<Service> findByDepartmentCode(String departmentCode);
}