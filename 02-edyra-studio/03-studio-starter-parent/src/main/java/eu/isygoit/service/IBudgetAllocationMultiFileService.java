package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.BudgetAllocation;

public interface IBudgetAllocationMultiFileService extends IMultiFileTenantServiceOperations<Long, BudgetAllocation> {

}
