package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.model.Institution;

public interface IInstitutionService extends ICrudTenantServiceOperations<Long, Institution> {

}
