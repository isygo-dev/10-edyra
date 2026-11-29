package eu.isygoit.repository;

import eu.isygoit.model.Kpi;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KpiRepository extends JpaPagingAndSortingTenantAssignableRepository<Kpi, Long> {

}