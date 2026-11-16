package eu.isygoit.repository;

import eu.isygoit.model.StatusChange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusChangeRepository extends JpaRepository<StatusChange, Long> {

    /**
     * History of one student or enrollment, most recent first.
     */
    @Query("select c from StatusChange c where lower(c.tenant) = lower(coalesce(:tenant, '')) "
            + "and c.subjectType = :subjectType and c.subjectRef = :subjectRef "
            + "order by c.changedAt desc, c.id desc")
    List<StatusChange> findHistory(@Param("tenant") String tenant,
                                   @Param("subjectType") String subjectType,
                                   @Param("subjectRef") String subjectRef);
}
