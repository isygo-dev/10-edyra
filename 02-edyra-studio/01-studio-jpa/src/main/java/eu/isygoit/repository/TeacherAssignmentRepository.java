package eu.isygoit.repository;

import eu.isygoit.model.TeacherAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherAssignmentRepository
        extends JpaRepository<TeacherAssignment, Long>, JpaSpecificationExecutor<TeacherAssignment> {

    @Query("select a from TeacherAssignment a where lower(a.tenant) = lower(:tenant) "
            + "and a.teacherCode = :teacher and a.id = :id")
    Optional<TeacherAssignment> findOwned(@Param("tenant") String tenant, @Param("teacher") String teacher,
                                          @Param("id") Long id);
}
