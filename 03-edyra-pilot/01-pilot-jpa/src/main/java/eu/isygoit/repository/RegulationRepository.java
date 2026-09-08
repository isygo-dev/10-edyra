package eu.isygoit.repository;

import eu.isygoit.enums.IEnumRegulationCategory;
import eu.isygoit.model.Regulation;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegulationRepository extends JpaPagingAndSortingTenantAssignableRepository<Regulation, Long> {

    Optional<Regulation> findByTenantAndCategoryAndKey(String tenant, IEnumRegulationCategory.Types category, String key);

    List<Regulation> findByTenantAndCategory(String tenant, IEnumRegulationCategory.Types category);

    List<Regulation> findByTenantAndActiveTrue(String tenant);
}