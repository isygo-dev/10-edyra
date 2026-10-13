package eu.isygoit.repository;

import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolYearRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolYear, Long> {

}