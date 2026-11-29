package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.model.Parent;

/**
 * Single-file upload / retrieval service for {@link Parent}.
 * <p>
 * Mirrors {@link IInstitutionFileService} for consistency across the studio domain.
 */
public interface IParentFileService extends IFileTenantServiceOperations<Long, Parent> {
}