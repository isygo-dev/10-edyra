package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.RetentionPolicy;

public interface IRetentionPolicyService extends ICrudTenantServiceOperations<Long, RetentionPolicy> {
}