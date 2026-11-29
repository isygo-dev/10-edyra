package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.BudgetLineItem;

public interface IBudgetLineMultiFileService extends IMultiFileTenantServiceOperations<Long, BudgetLineItem> {

}
