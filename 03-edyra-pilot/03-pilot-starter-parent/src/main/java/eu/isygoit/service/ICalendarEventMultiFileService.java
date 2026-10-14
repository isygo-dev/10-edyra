package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.CalendarEvent;

public interface ICalendarEventMultiFileService extends IMultiFileTenantServiceOperations<Long, CalendarEvent> {

}
