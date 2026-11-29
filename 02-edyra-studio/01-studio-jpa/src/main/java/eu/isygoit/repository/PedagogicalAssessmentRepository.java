package eu.isygoit.repository;

import eu.isygoit.model.PedagogicalAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedagogicalAssessmentRepository extends JpaRepository<PedagogicalAssessment, Long> {

    @Query("select a from PedagogicalAssessment a where lower(a.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(a.periodCode) = lower(coalesce(:periodCode, '')) order by a.schoolLevelCode, a.classCode, a.subjectCode")
    List<PedagogicalAssessment> findByTenantAndPeriod(@Param("tenant") String tenant,
                                                      @Param("periodCode") String periodCode);

    @Query("select a from PedagogicalAssessment a where a.id = :id and lower(a.tenant) = lower(coalesce(:tenant, ''))")
    Optional<PedagogicalAssessment> findByTenantAndId(@Param("tenant") String tenant, @Param("id") Long id);

    @Query("select a from PedagogicalAssessment a where lower(a.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(a.periodCode) = lower(coalesce(:periodCode, '')) " +
            "and lower(a.schoolLevelCode) = lower(coalesce(:levelCode, '')) " +
            "and lower(a.classCode) = lower(coalesce(:classCode, '')) " +
            "and lower(a.subjectCode) = lower(coalesce(:subjectCode, ''))")
    List<PedagogicalAssessment> findScope(@Param("tenant") String tenant,
                                          @Param("periodCode") String periodCode,
                                          @Param("levelCode") String levelCode,
                                          @Param("classCode") String classCode,
                                          @Param("subjectCode") String subjectCode);

    @Query("select a from PedagogicalAssessment a where lower(a.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(a.periodCode) = lower(coalesce(:periodCode, '')) " +
            "and lower(a.schoolLevelCode) = lower(coalesce(:levelCode, '')) " +
            "and lower(a.classCode) = lower(coalesce(:classCode, '')) " +
            "and lower(a.subjectCode) = lower(coalesce(:subjectCode, '')) order by a.comparisonKey")
    List<PedagogicalAssessment> findScopeOrdered(@Param("tenant") String tenant,
                                                 @Param("periodCode") String periodCode,
                                                 @Param("levelCode") String levelCode,
                                                 @Param("classCode") String classCode,
                                                 @Param("subjectCode") String subjectCode);
}
