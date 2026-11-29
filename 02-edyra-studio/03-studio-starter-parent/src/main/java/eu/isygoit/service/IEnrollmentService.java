package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Enrollment;

public interface IEnrollmentService extends ICrudTenantServiceOperations<Long, Enrollment> {
}