package eu.isygoit.repository;

import eu.isygoit.model.CalendarEventLinkedFile;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CalendarEventLinkedFileRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<CalendarEventLinkedFile, Long> {
}
