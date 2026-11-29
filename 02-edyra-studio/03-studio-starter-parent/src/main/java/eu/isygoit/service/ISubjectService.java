package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Subject;

public interface ISubjectService extends ICrudTenantServiceOperations<Long, Subject> {
}