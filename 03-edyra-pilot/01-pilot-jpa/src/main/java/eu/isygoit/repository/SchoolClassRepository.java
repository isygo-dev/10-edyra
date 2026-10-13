package eu.isygoit.repository;

import eu.isygoit.model.SchoolClass;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolClassRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolClass, Long> {

}