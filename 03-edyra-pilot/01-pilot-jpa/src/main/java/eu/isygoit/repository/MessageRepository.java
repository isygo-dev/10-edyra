package eu.isygoit.repository;

import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.model.Message;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MessageRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Message, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Message> findByTenantIgnoreCaseAndId(String tenant, Long id);

    @Query(value = """
            SELECT m
            FROM Message m
            WHERE m.tenant = :tenant AND m.status = :status
            ORDER BY CASE WHEN m.sendDate IS NULL THEN 1 ELSE 0 END,
                     m.sendDate DESC, m.id DESC
            """,
            countQuery = """
                    SELECT COUNT(m)
                    FROM Message m
                    WHERE m.tenant = :tenant AND m.status = :status
                    """)
    Page<Message> findByTenantAndStatusOrderByRecent(
            @Param("tenant") String tenant,
            @Param("status") IEnumMessageStatus.Types status,
            Pageable pageable);
}