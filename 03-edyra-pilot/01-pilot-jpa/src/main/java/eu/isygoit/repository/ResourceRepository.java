package eu.isygoit.repository;

import eu.isygoit.enums.IEnumResourceCategory;
import eu.isygoit.enums.IEnumResourceStatus;
import eu.isygoit.model.Resource;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Resource, Long> {

    List<Resource> findByTenantAndStatus(String tenant, IEnumResourceStatus.Types status);

    List<Resource> findByTenantAndCategory(String tenant, IEnumResourceCategory.Types category);
}