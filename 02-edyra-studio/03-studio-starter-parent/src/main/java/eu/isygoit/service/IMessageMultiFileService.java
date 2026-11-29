package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Message;

/**
 * Multi-file upload / retrieval service for {@link Message}.
 * <p>
 * Mirrors {@link IInstitutionMultiFileService} for consistency across the studio domain.
 */
public interface IMessageMultiFileService extends IMultiFileTenantServiceOperations<Long, Message> {
}