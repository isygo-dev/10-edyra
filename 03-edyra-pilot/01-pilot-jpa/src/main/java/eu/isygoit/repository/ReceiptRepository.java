package eu.isygoit.repository;

import eu.isygoit.model.Receipt;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReceiptRepository extends JpaPagingAndSortingTenantAssignableRepository<Receipt, Long> {

}