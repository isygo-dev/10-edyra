package eu.isygoit.repository;

import eu.isygoit.model.Project;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Project, Long> {

}