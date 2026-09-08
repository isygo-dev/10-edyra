package eu.isygoit.repository;

import eu.isygoit.model.Enrollment;
import eu.isygoit.model.Payment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaPagingAndSortingTenantAssignableRepository<Payment, Long> {

    List<Payment> findByTenantAndEnrollmentOrderByPaymentDateDesc(String tenant, Enrollment enrollment);

    List<Payment> findByTenantAndEnrollmentAndPaymentDateBetween(String tenant, Enrollment enrollment, LocalDate from, LocalDate to);
}