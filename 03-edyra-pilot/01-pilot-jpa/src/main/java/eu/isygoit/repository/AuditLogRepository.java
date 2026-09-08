package eu.isygoit.repository;

import eu.isygoit.model.AuditLog;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaPagingAndSortingTenantAssignableRepository<AuditLog, Long> {

    List<AuditLog> findByTenantAndUserIdOrderByTimestampDesc(String tenant, String userId);

    Page<AuditLog> findByTenantAndAction(String tenant, String action, Pageable pageable);

    Page<AuditLog> findByTenantAndTimestampBetween(String tenant, LocalDateTime from, LocalDateTime to, Pageable pageable);
}