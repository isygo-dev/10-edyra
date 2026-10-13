package eu.isygoit.repository;

import eu.isygoit.model.Resource;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResourceRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Resource, Long> {

}