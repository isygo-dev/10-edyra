package eu.isygoit.repository;

import eu.isygoit.model.Parent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Parent, Long> {

}