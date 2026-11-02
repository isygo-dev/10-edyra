package eu.isygoit.repository;

import eu.isygoit.model.CanteenMenu;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CanteenMenuRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CanteenMenu, Long> {
}
