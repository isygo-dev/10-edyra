package eu.isygoit.repository;

import eu.isygoit.model.Milestone;
import eu.isygoit.model.Project;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MilestoneRepository extends JpaPagingAndSortingTenantAssignableRepository<Milestone, Long> {

    List<Milestone> findByTenantAndProjectOrderByDueDateAsc(String tenant, Project project);

    List<Milestone> findByTenantAndProjectAndCompletedFalseAndDueDateBefore(String tenant, Project project, LocalDate date);

    @Modifying
    @Transactional
    void deleteByProjectId(@Param("projectId") Long projectId);
}