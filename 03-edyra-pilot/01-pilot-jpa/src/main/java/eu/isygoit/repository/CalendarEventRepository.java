package eu.isygoit.repository;

import eu.isygoit.model.CalendarEvent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CalendarEventRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CalendarEvent, Long> {

}