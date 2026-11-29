package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.BudgetLineItem;

public interface IBudgetLineService extends ICrudTenantServiceOperations<Long, BudgetLineItem> {

}
