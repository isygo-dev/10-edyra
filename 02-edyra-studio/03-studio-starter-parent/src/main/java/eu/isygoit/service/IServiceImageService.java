package eu.isygoit.service;

import eu.isygoit.com.rest.controller.impl.tenancy.IImageTenantServiceOperations;
import eu.isygoit.model.Service;

/**
 * Image upload / retrieval service for {@link Service}.
 * <p>Mirrors {@link IStudentImageService} for consistency across the studio domain.
 */
public interface IServiceImageService extends IImageTenantServiceOperations<Long, Service> {
}