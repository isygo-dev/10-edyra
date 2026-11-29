package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Service;

/**
 * CRUD service for {@link Service}.
 * <p>Mirrors {@link IStudentService} for consistency across the studio domain.
 */
public interface IServiceService extends ICrudTenantServiceOperations<Long, Service> {
}