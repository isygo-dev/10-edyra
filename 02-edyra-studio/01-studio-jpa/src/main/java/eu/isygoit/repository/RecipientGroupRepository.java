package eu.isygoit.repository;

import eu.isygoit.model.RecipientGroup;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecipientGroupRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<RecipientGroup, Long> {

}