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

}