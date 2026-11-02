package eu.isygoit.repository;

import eu.isygoit.model.Subject;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Subject, Long> {

    @Query("SELECT COUNT(s) FROM Subject s WHERE lower(s.tenant) = lower(:tenant)")
    long countByTenant(@Param("tenant") String tenant);
}