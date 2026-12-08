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

    @Query("select s from Staff s where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(s.accountCode) = lower(coalesce(:accountCode, ''))")
    List<Staff> findAllByTenantAndAccountCode(@Param("tenant") String tenant, @Param("accountCode") String accountCode);

    @Query("select s from Staff s where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(s.email) = lower(coalesce(:email, ''))")
    List<Staff> findAllByTenantAndEmail(@Param("tenant") String tenant, @Param("email") String email);

    @Query("SELECT COUNT(s) FROM Staff s WHERE lower(s.tenant) = lower(coalesce(:tenant, '')) AND s.status = 'ACTIVE'")
    long countActiveStaff(@Param("tenant") String tenant);

    @Query("select s.city as city, s.postalCode as postalCode, s.country as country, count(s) as count "
            + "from Staff s "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) and s.city is not null and trim(s.city) <> '' "
            + "and s.role <> 'TEACHER' "
            + "group by s.city, s.postalCode, s.country")
    List<StaffLocationCountView> findNonTeacherLocationCountsByTenant(@Param("tenant") String tenant);

    @Query("select s from Staff s where lower(s.tenant) = lower(coalesce(:tenant, '')) and s.role = 'TEACHER'")
    List<Staff> findAllTeacher(@Param("tenant") String tenant);

    @Query("""
            select s
            from Staff s
            where lower(s.tenant) = lower(coalesce(:tenant, ''))
              and s.role = 'TEACHER'
              and not exists (
                  select 1
                  from Teacher t
                  where lower(t.tenant) = lower(s.tenant)
                    and t.staff = s.code
              )
            """)
    List<Staff> findAllTeacherNoltLinked(@Param("tenant") String tenant);

    interface StaffLocationCountView {
        String getCity();

        String getPostalCode();

        String getCountry();

        long getCount();
    }
}