package eu.isygoit.repository;

import eu.isygoit.model.Student;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Student, Long> {

    /**
     * Address columns of every student of the tenant that has a city, straight from the database (no entities).
     */
    @Query("select s.id as id, s.code as code, s.firstName as firstName, s.lastName as lastName, "
            + "s.address as address, s.city as city, s.postalCode as postalCode, s.country as country, "
            + "s.status as status "
            + "from Student s "
            + "where lower(s.tenant) = lower(:tenant) and s.city is not null and trim(s.city) <> ''")
    List<StudentLocationView> findLocationsByTenant(@Param("tenant") String tenant);

    /**
     * The students that have the given parent (by business code) as father or mother in any of their family
     * units, ordered by name.
     */
    @Query("select distinct s from Student s join s.parents l "
            + "where lower(s.tenant) = lower(:tenant) and (l.father = :parentCode or l.mother = :parentCode) "
            + "order by s.lastName, s.firstName")
    List<Student> findChildrenOfParent(@Param("tenant") String tenant, @Param("parentCode") String parentCode);

    @Query("SELECT COUNT(s) FROM Student s WHERE lower(s.tenant) = lower(:tenant) AND s.status = 'ACTIVE'")
    long countActiveStudents(@Param("tenant") String tenant);

    @Query("select distinct s.code from Student s join s.classes c " +
            "where lower(s.tenant) = lower(:tenant) and lower(c.tenant) = lower(:tenant) " +
            "and lower(c.code) = lower(:classCode)")
    List<String> findCodesInClass(@Param("tenant") String tenant, @Param("classCode") String classCode);

    @Query("select s.city as city, s.postalCode as postalCode, s.country as country, count(s) as count "
            + "from Student s "
            + "where lower(s.tenant) = lower(:tenant) and s.city is not null and trim(s.city) <> '' "
            + "group by s.city, s.postalCode, s.country")
    List<StudentLocationCountView> findLocationCountsByTenant(@Param("tenant") String tenant);

    interface StudentLocationCountView {
        String getCity();

        String getPostalCode();

        String getCountry();

        long getCount();
    }
}
