package eu.isygoit.repository;

import eu.isygoit.model.Report;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Report, Long> {

}