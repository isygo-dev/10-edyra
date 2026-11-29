package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.StudentHealthEvent;

public interface IStudentHealthEventService extends ICrudTenantServiceOperations<Long, StudentHealthEvent> {
}
