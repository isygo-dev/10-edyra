package eu.isygoit.repository;

import eu.isygoit.model.Payment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface PaymentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Payment, Long> {

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE lower(p.tenant) = lower(:tenant) AND p.paymentDate BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByTenant(@Param("tenant") String tenant, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}