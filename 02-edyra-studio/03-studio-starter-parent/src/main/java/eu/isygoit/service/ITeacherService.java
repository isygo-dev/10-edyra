package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Teacher;

public interface ITeacherService extends ICrudTenantServiceOperations<Long, Teacher> {
}