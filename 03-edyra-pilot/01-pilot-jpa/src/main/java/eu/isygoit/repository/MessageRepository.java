package eu.isygoit.repository;

import eu.isygoit.model.Message;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaPagingAndSortingTenantAssignableRepository<Message, Long> {

}