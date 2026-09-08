package eu.isygoit.repository;

import eu.isygoit.enums.IEnumComplianceStatus;
import eu.isygoit.model.Compliance;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ComplianceRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Compliance, Long> {

    List<Compliance> findByTenantAndStatus(String tenant, IEnumComplianceStatus.Types status);

    List<Compliance> findByTenantAndNextAssessmentDateBefore(String tenant, LocalDate date);
}