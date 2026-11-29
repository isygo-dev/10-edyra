package eu.isygoit.repository;

import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.model.Assignment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaPagingAndSortingTenantAssignableRepository<Assignment, Long> {

    /**
     * Class code, class name and school level name of the live assignments of an enrollment, as
     * {@code [code, name, levelName]} rows, most recent
     * assignment first. Read with no entity graph, so it is safe outside a transaction.
     */
    @Query("select a.schoolClass, c.name, l.name from Assignment a "
            + "join SchoolClass c on c.code = a.schoolClass and lower(c.tenant) = lower(a.tenant) "
            + "left join SchoolLevel l on l.code = c.schoolLevel and lower(l.tenant) = lower(c.tenant) "
            + "where lower(a.tenant) = lower(coalesce(:tenant, '')) and a.enrollment = :enrollment "
            + "and a.status in :statuses "
            + "order by a.assignmentDate desc, a.id desc")
    List<Object[]> findClassesOfEnrollment(@Param("tenant") String tenant,
                                           @Param("enrollment") Long enrollment,
                                           @Param("statuses") Collection<IEnumAssignmentStatus.Types> statuses);

    /**
     * The assignments of an enrollment that are in one of the given statuses.
     */
    @Query("select a from Assignment a where lower(a.tenant) = lower(coalesce(:tenant, '')) "
            + "and a.enrollment = :enrollment and a.status in :statuses")
    List<Assignment> findOfEnrollmentWithStatus(@Param("tenant") String tenant,
                                                @Param("enrollment") Long enrollment,
                                                @Param("statuses") Collection<IEnumAssignmentStatus.Types> statuses);
}
