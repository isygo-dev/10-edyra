package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Parent;

/**
 * Multi-file upload / retrieval service for {@link Parent}.
 * <p>
 * Mirrors {@link IInstitutionMultiFileService} for consistency across the studio domain.
 */
public interface IParentMultiFileService extends IMultiFileTenantServiceOperations<Long, Parent> {
}