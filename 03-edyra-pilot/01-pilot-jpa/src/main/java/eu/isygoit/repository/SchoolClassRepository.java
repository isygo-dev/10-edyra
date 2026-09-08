package eu.isygoit.repository;

import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClassRepository extends JpaPagingAndSortingTenantAssignableRepository<SchoolClass, Long> {

    Optional<SchoolClass> findByTenantAndNameAndSchoolYear(String tenant, String name, SchoolYear schoolYear);

    List<SchoolClass> findByTenantAndSchoolYearAndStatus(String tenant, SchoolYear schoolYear, IEnumClassStatus.Types status);

    List<SchoolClass> findByTenantAndSchoolYear(String tenant, SchoolYear schoolYear);
}