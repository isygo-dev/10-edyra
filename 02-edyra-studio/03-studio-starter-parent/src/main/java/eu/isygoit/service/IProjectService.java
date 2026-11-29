package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Project;

public interface IProjectService extends ICrudTenantServiceOperations<Long, Project> {
}