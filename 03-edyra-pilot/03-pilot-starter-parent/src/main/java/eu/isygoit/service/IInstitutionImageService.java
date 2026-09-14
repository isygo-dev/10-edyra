package eu.isygoit.service;

import eu.isygoit.com.rest.controller.impl.tenancy.IImageTenantServiceOperations;
import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.model.Institution;

public interface IInstitutionImageService extends IImageTenantServiceOperations<Long, Institution> {

}
