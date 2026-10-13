package eu.isygoit.repository;

import eu.isygoit.model.Payment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Payment, Long> {

}