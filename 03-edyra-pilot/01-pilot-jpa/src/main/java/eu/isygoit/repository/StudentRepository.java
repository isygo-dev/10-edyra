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
}
