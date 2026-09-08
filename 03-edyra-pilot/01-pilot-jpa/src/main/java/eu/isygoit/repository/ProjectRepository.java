package eu.isygoit.repository;

import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.model.Project;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaPagingAndSortingTenantAssignableRepository<Project, Long> {

    Optional<Project> findByTenantAndName(String tenant, String name);

    List<Project> findByTenantAndStatus(String tenant, IEnumProjectStatus.Types status);
}