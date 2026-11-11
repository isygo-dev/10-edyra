package eu.isygoit.repository;

import eu.isygoit.model.AcademicAssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcademicAssessmentResultRepository extends JpaRepository<AcademicAssessmentResult, Long> {

    @Query("select r from AcademicAssessmentResult r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.assessmentId in :assessmentIds")
    List<AcademicAssessmentResult> findByAssessmentIds(@Param("tenant") String tenant,
                                                       @Param("assessmentIds") List<Long> assessmentIds);

    @Query("select r from AcademicAssessmentResult r where lower(r.tenant) = lower(coalesce(:tenant, '')) " +
            "and r.assessmentId = :assessmentId order by r.studentCode")
    List<AcademicAssessmentResult> findByAssessment(@Param("tenant") String tenant,
                                                    @Param("assessmentId") Long assessmentId);
}
