package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Service;

/**
 * Multi-file upload / retrieval service for {@link Service}.
 * <p>Mirrors {@link IStudentMultiFileService} for consistency across the studio domain.
 */
public interface IServiceMultiFileService extends IMultiFileTenantServiceOperations<Long, Service> {
}