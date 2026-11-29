package eu.isygoit.repository;

import eu.isygoit.model.CanteenMenu;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CanteenMenuRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CanteenMenu, Long> {

    /**
     * Menus whose meal date falls in [start, end] (both inclusive).
     * Tenant filtering is handled by the parent repository contract.
     */
    List<CanteenMenu> findByMealDateBetweenOrderByMealDateAsc(LocalDate start, LocalDate end);
}