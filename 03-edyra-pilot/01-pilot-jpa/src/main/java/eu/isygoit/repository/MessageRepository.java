package eu.isygoit.repository;

import eu.isygoit.enums.IEnumMessageStatus;
import eu.isygoit.enums.IEnumMessageType;
import eu.isygoit.model.Message;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaPagingAndSortingTenantAssignableRepository<Message, Long> {

    List<Message> findByTenantAndStatus(String tenant, IEnumMessageStatus.Types status);

    List<Message> findByTenantAndType(String tenant, IEnumMessageType.Types type);

    List<Message> findByTenantAndExpiryDateBeforeAndStatus(String tenant, LocalDateTime expiryDate, IEnumMessageStatus.Types status);
}