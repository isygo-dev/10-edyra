package eu.isygoit.repository;

import eu.isygoit.model.CanteenReservation;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CanteenReservationRepository
        extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CanteenReservation, Long> {
}
