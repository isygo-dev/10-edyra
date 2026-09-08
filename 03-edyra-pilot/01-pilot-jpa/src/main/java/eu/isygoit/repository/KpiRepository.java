package eu.isygoit.repository;

import eu.isygoit.enums.IEnumKpiCategory;
import eu.isygoit.enums.IEnumKpiStatus;
import eu.isygoit.model.Kpi;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KpiRepository extends JpaPagingAndSortingTenantAssignableRepository<Kpi, Long> {

    Optional<Kpi> findByTenantAndName(String tenant, String name);

    List<Kpi> findByTenantAndCategory(String tenant, IEnumKpiCategory.Types category);

    List<Kpi> findByTenantAndStatus(String tenant, IEnumKpiStatus.Types status);

    List<Kpi> findByTenantAndActiveTrue(String tenant);
}