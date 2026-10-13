package eu.isygoit.repository;

import eu.isygoit.model.Milestone;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MilestoneRepository extends JpaPagingAndSortingTenantAssignableRepository<Milestone, Long> {

}