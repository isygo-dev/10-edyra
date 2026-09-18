package eu.isygoit.repository;

import eu.isygoit.model.TimeTable;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TimeTableRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TimeTable, Long> {

}