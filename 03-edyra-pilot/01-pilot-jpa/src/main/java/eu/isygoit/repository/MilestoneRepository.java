package eu.isygoit.repository;

import eu.isygoit.model.Milestone;
import org.springframework.stereotype.Repository;

@Repository
public interface MilestoneRepository extends JpaPagingAndSortingRepository<Milestone, Long> {

}