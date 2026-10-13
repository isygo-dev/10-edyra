package eu.isygoit.repository;

import eu.isygoit.model.SchoolLevel;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolLevelRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolLevel, Long> {

}