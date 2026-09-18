package eu.isygoit.repository;

import eu.isygoit.model.Enrollment;
import eu.isygoit.model.Payment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Payment, Long> {

}