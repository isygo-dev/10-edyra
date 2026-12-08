package eu.isygoit.repository;

import eu.isygoit.model.Staff;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Staff, Long> {

    @Query("select s from Staff s where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(s.code) = lower(coalesce(:code, ''))")
    Optional<Staff> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("SELECT COUNT(s) FROM Staff s WHERE lower(s.tenant) = lower(coalesce(:tenant, '')) AND s.status = 'ACTIVE'")
    long countActiveStaff(@Param("tenant") String tenant);
}
