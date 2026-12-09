package eu.isygoit.repository;

import eu.isygoit.model.Teacher;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Teacher, Long> {

    @Query("SELECT t FROM Teacher t WHERE lower(t.tenant) = lower(coalesce(:tenant, '')) AND lower(t.code) = lower(coalesce(:code, ''))")
    Optional<Teacher> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("SELECT DISTINCT t FROM Teacher t LEFT JOIN FETCH t.teachingLevels " +
            "LEFT JOIN FETCH t.mainSubjectRef " +
            "LEFT JOIN FETCH t.secondarySubjects " +
            "WHERE lower(t.tenant) = lower(coalesce(:tenant, '')) AND lower(t.staff) = lower(coalesce(:staff, ''))")
    List<Teacher> findAllByTenantAndStaff(@Param("tenant") String tenant, @Param("staff") String staff);

    @Query("SELECT COUNT(t) FROM Teacher t JOIN t.staffRef s WHERE lower(t.tenant) = lower(coalesce(:tenant, '')) AND s.status = 'ACTIVE'")
    long countActiveTeachers(@Param("tenant") String tenant);

    @Query("SELECT DISTINCT t FROM Teacher t LEFT JOIN FETCH t.staffRef " +
            "LEFT JOIN FETCH t.mainSubjectRef " +
            "LEFT JOIN FETCH t.secondarySubjects " +
            "LEFT JOIN FETCH t.teachingLevels " +
            "WHERE lower(t.tenant) = lower(coalesce(:tenant, ''))")
    List<Teacher> findScheduleCandidatesByTenant(@Param("tenant") String tenant);

    @Query("SELECT DISTINCT t FROM Teacher t LEFT JOIN FETCH t.staffRef " +
            "LEFT JOIN FETCH t.mainSubjectRef " +
            "LEFT JOIN FETCH t.secondarySubjects " +
            "LEFT JOIN FETCH t.teachingLevels " +
            "WHERE lower(t.tenant) = lower(coalesce(:tenant, '')) AND t.code IN :codes")
    List<Teacher> findScheduleCandidatesByTenantAndCodes(@Param("tenant") String tenant,
                                                         @Param("codes") Collection<String> codes);

    @Query("SELECT DISTINCT s.email AS email, s.firstName AS firstName, s.lastName AS lastName " +
            "FROM Teacher t JOIN t.staffRef s " +
            "WHERE lower(t.tenant) = lower(coalesce(:tenant, '')) AND lower(s.tenant) = lower(coalesce(:tenant, '')) AND t.code IN :codes")
    @Transactional(readOnly = true)
    List<RecipientEmailProjection> findRecipientsByTenantAndCodes(@Param("tenant") String tenant,
                                                                  @Param("codes") Collection<String> codes);

    @Query("select s.city as city, s.postalCode as postalCode, s.country as country, count(t) as count "
            + "from Teacher t join t.staffRef s "
            + "where lower(t.tenant) = lower(coalesce(:tenant, '')) and s.city is not null and trim(s.city) <> '' "
            + "group by s.city, s.postalCode, s.country")
    List<TeacherLocationCountView> findLocationCountsByTenant(@Param("tenant") String tenant);

    interface TeacherLocationCountView {
        String getCity();

        String getPostalCode();

        String getCountry();

        long getCount();
    }
}