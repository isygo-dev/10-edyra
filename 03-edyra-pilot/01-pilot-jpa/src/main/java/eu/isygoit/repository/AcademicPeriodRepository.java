package eu.isygoit.repository;

import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcademicPeriodRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<AcademicPeriod, Long> {

    List<AcademicPeriod> findByTenantAndActiveTrue(String tenant);
}