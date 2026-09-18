package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Receipt;

public interface IReceiptService extends ICrudTenantServiceOperations<Long, Receipt> {
}