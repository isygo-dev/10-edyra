package eu.isygoit.repository;

import eu.isygoit.model.Staff;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StaffRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Staff, Long> {

    @Query("SELECT COUNT(s) FROM Staff s WHERE lower(s.tenant) = lower(:tenant) AND s.status = 'ACTIVE'")
    long countActiveStaff(@Param("tenant") String tenant);

    @Query("select s.city as city, s.postalCode as postalCode, s.country as country, count(s) as count "
            + "from Staff s "
            + "where lower(s.tenant) = lower(:tenant) and s.city is not null and trim(s.city) <> '' "
            + "and s.role <> 'TEACHER' "
            + "group by s.city, s.postalCode, s.country")
    List<StaffLocationCountView> findNonTeacherLocationCountsByTenant(@Param("tenant") String tenant);

    interface StaffLocationCountView {
        String getCity();
        String getPostalCode();
        String getCountry();
        long getCount();
    }
}