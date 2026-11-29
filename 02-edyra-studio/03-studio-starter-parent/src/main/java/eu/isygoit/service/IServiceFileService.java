package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.model.Service;

/**
 * Single-file upload / retrieval service for {@link Service}.
 * <p>Mirrors {@link IStudentFileService} for consistency across the studio domain.
 */
public interface IServiceFileService extends IFileTenantServiceOperations<Long, Service> {
}