package eu.isygoit.repository;

import eu.isygoit.model.AuditLog;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaPagingAndSortingTenantAssignableRepository<AuditLog, Long> {

}