package eu.isygoit.repository;

import eu.isygoit.model.PedagogicalImprovementAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedagogicalImprovementActionRepository extends JpaRepository<PedagogicalImprovementAction, Long> {

    @Query("select a from PedagogicalImprovementAction a where lower(a.tenant) = lower(coalesce(:tenant, '')) " +
            "and lower(a.reevaluationPeriodCode) = lower(coalesce(:periodCode, '')) order by a.id")
    List<PedagogicalImprovementAction> findByReevaluationPeriod(@Param("tenant") String tenant,
                                                                @Param("periodCode") String periodCode);

    @Query("select a from PedagogicalImprovementAction a where lower(a.tenant) = lower(coalesce(:tenant, '')) " +
            "and (lower(a.baselinePeriodCode) = lower(coalesce(:periodCode, '')) " +
            "or lower(a.reevaluationPeriodCode) = lower(coalesce(:periodCode, ''))) order by a.id")
    List<PedagogicalImprovementAction> findByBaselineOrReevaluationPeriod(@Param("tenant") String tenant,
                                                                          @Param("periodCode") String periodCode);
}
