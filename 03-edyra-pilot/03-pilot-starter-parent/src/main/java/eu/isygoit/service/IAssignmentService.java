package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Assignment;

public interface IAssignmentService extends ICrudTenantServiceOperations<Long, Assignment> {
}