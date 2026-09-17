package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.Parent;

/**
 * CRUD service for {@link Parent}.
 * <p>
 * Mirrors {@link IInstitutionService} for consistency across the pilot domain.
 */
public interface IParentService extends ICrudTenantServiceOperations<Long, Parent> {
}