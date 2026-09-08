package eu.isygoit.repository;

import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicPeriodRepository extends JpaPagingAndSortingTenantAssignableRepository<AcademicPeriod, Long> {

    Optional<AcademicPeriod> findByTenantAndNameAndSchoolYear(String tenant, String name, SchoolYear schoolYear);

    List<AcademicPeriod> findByTenantAndSchoolYearOrderByStartDate(String tenant, SchoolYear schoolYear);

    List<AcademicPeriod> findByTenantAndActiveTrue(String tenant);
}