package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.service.ICalendarEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = CalendarEventRepository.class)
public class CalendarEventService
        extends CrudTenantService<Long, CalendarEvent, CalendarEventRepository>
        implements ICalendarEventService {
}