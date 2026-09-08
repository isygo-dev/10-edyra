package eu.isygoit.repository;

import eu.isygoit.model.RetentionPolicy;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RetentionPolicyRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<RetentionPolicy, Long> {

    List<RetentionPolicy> findByTenantAndActiveTrue(String tenant);

    List<RetentionPolicy> findByTenantAndDataCategory(String tenant, String dataCategory);
}