package eu.isygoit.repository;

import eu.isygoit.model.InstitutionProfile;
import org.springframework.stereotype.Repository;

@Repository
public interface InstitutionProfileRepository extends JpaPagingAndSortingRepository<InstitutionProfile, Long> {

}