package eu.isygoit.repository;

import eu.isygoit.model.RiskAssessment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RiskAssessmentRepository extends JpaPagingAndSortingTenantAssignableRepository<RiskAssessment, Long> {

}