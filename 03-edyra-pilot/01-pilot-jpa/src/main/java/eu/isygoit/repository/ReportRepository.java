package eu.isygoit.repository;

import eu.isygoit.enums.IEnumReportType;
import eu.isygoit.model.Report;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Report, Long> {

}