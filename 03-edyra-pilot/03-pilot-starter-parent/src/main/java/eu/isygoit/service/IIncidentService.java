package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Incident;

public interface IIncidentService extends ICrudTenantServiceOperations<Long, Incident> {
}