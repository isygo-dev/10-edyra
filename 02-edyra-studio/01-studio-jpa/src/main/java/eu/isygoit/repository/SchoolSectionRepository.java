package eu.isygoit.repository;

import eu.isygoit.model.SchoolSection;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SchoolSectionRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolSection, Long> {

}