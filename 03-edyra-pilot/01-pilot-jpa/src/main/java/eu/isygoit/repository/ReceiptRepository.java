package eu.isygoit.repository;

import eu.isygoit.model.Message;
import eu.isygoit.model.Receipt;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ReceiptRepository extends JpaPagingAndSortingTenantAssignableRepository<Receipt, Long> {

    List<Receipt> findByTenantAndMessage(String tenant, Message message);

    @Modifying
    @Transactional
    void deleteByMessageId(@Param("messageId") Long messageId);
}