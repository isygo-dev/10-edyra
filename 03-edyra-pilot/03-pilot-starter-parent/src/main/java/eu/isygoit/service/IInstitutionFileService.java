package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Institution;

public interface IInstitutionFileService extends IFileTenantServiceOperations<Long, Institution> {

}
