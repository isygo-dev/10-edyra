package eu.isygoit.repository;

import eu.isygoit.model.CanteenBillingEntry;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CanteenBillingEntryRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CanteenBillingEntry, Long> {
}
