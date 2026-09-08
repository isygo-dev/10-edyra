package eu.isygoit.repository;

import eu.isygoit.enums.IEnumEventCategory;
import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CalendarEventRepository extends JpaPagingAndSortingTenantAssignableRepository<CalendarEvent, Long> {

    List<CalendarEvent> findByTenantAndStartTimeBetween(String tenant, LocalDateTime from, LocalDateTime to);

    List<CalendarEvent> findByTenantAndCategory(String tenant, IEnumEventCategory.Types category);

    List<CalendarEvent> findByTenantAndOwner(String tenant, String owner);

    List<CalendarEvent> findByTenantAndStatus(String tenant, IEnumTimeSlotStatus.Types status);
}