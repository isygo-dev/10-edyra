package eu.isygoit.repository;

import eu.isygoit.enums.IEnumProjectStatus;
import eu.isygoit.model.Project;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Project, Long> {

}