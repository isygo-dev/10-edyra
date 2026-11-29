package eu.isygoit.repository;

import eu.isygoit.model.WellbeingFollowUpAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WellbeingFollowUpActionRepository extends JpaRepository<WellbeingFollowUpAction, Long> {

    @Query("SELECT a FROM WellbeingFollowUpAction a WHERE lower(a.tenant) = lower(coalesce(:tenant, '')) " +
            "AND a.followUp.id = :followUpId ORDER BY a.actionAt, a.id")
    List<WellbeingFollowUpAction> findByTenantAndFollowUpId(@Param("tenant") String tenant,
                                                            @Param("followUpId") Long followUpId);
}
