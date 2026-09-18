package eu.isygoit.repository;

import eu.isygoit.enums.IEnumClassStatus;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClassRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<SchoolClass, Long> {

}