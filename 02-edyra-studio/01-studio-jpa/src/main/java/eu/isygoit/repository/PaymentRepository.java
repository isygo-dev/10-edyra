package eu.isygoit.repository;

import eu.isygoit.model.Payment;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface PaymentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Payment, Long> {

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) AND p.paymentDate BETWEEN :startDate AND :endDate")
    Double sumAmountByTenant(@Param("tenant") String tenant, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(p.amount) as amount, COUNT(p.id) as paymentCount FROM Payment p " +
            "WHERE lower(p.tenant) = lower(coalesce(:tenant, '')) AND p.paymentDate BETWEEN :startDate AND :endDate")
    FinanceComparisonRevenueView findRevenueForComparison(
            @Param("tenant") String tenant,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    interface FinanceComparisonRevenueView {
        Double getAmount();

        Long getPaymentCount();
    }
}