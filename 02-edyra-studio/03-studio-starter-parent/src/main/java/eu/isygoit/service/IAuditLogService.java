package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.AuditLog;

public interface IAuditLogService extends ICrudTenantServiceOperations<Long, AuditLog> {
}