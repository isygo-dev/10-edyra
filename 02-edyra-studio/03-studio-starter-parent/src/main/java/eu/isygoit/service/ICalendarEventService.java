package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.CalendarEvent;

public interface ICalendarEventService extends ICrudTenantServiceOperations<Long, CalendarEvent> {
}