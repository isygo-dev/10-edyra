package eu.isygoit.repository;

import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SchoolYearRepository extends JpaPagingAndSortingTenantAssignableRepository<SchoolYear, Long> {

    List<SchoolYear> findByTenantAndActiveTrue(String tenant);
}