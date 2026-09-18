package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Compliance;

public interface IComplianceService extends ICrudTenantServiceOperations<Long, Compliance> {
}