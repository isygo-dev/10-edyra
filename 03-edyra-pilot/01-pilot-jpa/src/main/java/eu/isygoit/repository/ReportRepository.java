package eu.isygoit.repository;

import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.model.Report;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaPagingAndSortingTenantAssignableRepository<Report, Long> {

    Optional<Report> findByTenantAndName(String tenant, String name);

    List<Report> findByTenantAndType(String tenant, IEnumReportType.Types type);

    List<Report> findByTenantAndActiveTrue(String tenant);
}