package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.StudentTransportAssignment;

public interface IStudentTransportAssignmentService
        extends ICrudTenantServiceOperations<Long, StudentTransportAssignment> {
}
