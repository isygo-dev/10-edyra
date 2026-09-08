package eu.isygoit.repository;

import eu.isygoit.enums.IEnumRiskAssessmentStatus;
import eu.isygoit.enums.IEnumRiskLevel;
import eu.isygoit.model.RiskAssessment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RiskAssessmentRepository extends JpaPagingAndSortingTenantAssignableRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByTenantAndStatus(String tenant, IEnumRiskAssessmentStatus.Types status);

    List<RiskAssessment> findByTenantAndRiskLevel(String tenant, IEnumRiskLevel.Types riskLevel);

    List<RiskAssessment> findByTenantAndReviewDateBefore(String tenant, LocalDate date);
}