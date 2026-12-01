package eu.isygoit.repository;

import eu.isygoit.model.Subject;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface SubjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Subject, Long> {

    @Query("select s from Subject s where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(s.code) = lower(coalesce(:code, ''))")
    Optional<Subject> findByTenantAndCode(@Param("tenant") String tenant, @Param("code") String code);

    @Query("select s from Subject s where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(s.code) in :codes")
    List<Subject> findByTenantAndLowerCodes(@Param("tenant") String tenant,
                                            @Param("codes") Set<String> normalizedCodes);

    @Query("select count(sfl) from Subject s join s.subjectForLevels sfl " +
            "where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(s.code) = lower(coalesce(:subjectCode, '')) " +
            "and lower(sfl.tenant) = lower(coalesce(:tenant, '')) and lower(sfl.schoolLevel) = lower(coalesce(:levelCode, ''))")
    long countTenantSubjectLevelLinks(@Param("tenant") String tenant,
                                      @Param("subjectCode") String subjectCode,
                                      @Param("levelCode") String levelCode);

    @Query("SELECT COUNT(s) FROM Subject s WHERE lower(s.tenant) = lower(coalesce(:tenant, ''))")
    long countByTenant(@Param("tenant") String tenant);
}