package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Resource;

public interface IResourceService extends ICrudTenantServiceOperations<Long, Resource> {

}
