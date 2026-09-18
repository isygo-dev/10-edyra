package eu.isygoit.repository;

import eu.isygoit.model.*;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TimeTableSlotRepository extends JpaPagingAndSortingTenantAssignableRepository<TimeTableSlot, Long> {

}