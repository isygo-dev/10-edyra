package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Payment;

public interface IPaymentService extends ICrudTenantServiceOperations<Long, Payment> {
}