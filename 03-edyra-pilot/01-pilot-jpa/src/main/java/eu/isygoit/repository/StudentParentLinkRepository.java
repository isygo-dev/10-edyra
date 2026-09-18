package eu.isygoit.repository;

import eu.isygoit.model.StudentParentLink;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentParentLinkRepository extends JpaPagingAndSortingTenantAssignableRepository<StudentParentLink, Long> {

}