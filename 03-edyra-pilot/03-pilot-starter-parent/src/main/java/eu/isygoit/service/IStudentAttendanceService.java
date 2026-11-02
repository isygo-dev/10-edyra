package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.StudentAttendance;

public interface IStudentAttendanceService extends ICrudTenantServiceOperations<Long, StudentAttendance> {
}
