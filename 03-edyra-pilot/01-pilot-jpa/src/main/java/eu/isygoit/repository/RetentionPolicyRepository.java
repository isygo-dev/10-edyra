package eu.isygoit.repository;

import eu.isygoit.model.RetentionPolicy;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RetentionPolicyRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<RetentionPolicy, Long> {

}