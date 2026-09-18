package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.SchoolClass;

public interface ISchoolClassService extends ICrudTenantServiceOperations<Long, SchoolClass> {
}