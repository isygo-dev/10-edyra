package eu.isygoit.repository;

import eu.isygoit.model.TimeTable;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TimeTableRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<TimeTable, Long> {

    @Query("SELECT COUNT(t) FROM TimeTable t WHERE lower(t.tenant) = lower(:tenant) AND t.status = 'ACTIVE'")
    long countActiveByTenant(@Param("tenant") String tenant);
}