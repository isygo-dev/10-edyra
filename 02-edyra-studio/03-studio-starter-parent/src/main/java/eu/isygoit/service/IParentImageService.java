package eu.isygoit.service;

import eu.isygoit.com.rest.controller.impl.tenancy.IImageTenantServiceOperations;
import eu.isygoit.model.Parent;

/**
 * Image upload / retrieval service for {@link Parent}.
 * <p>
 * Mirrors {@link IInstitutionImageService} for consistency across the studio domain.
 */
public interface IParentImageService extends IImageTenantServiceOperations<Long, Parent> {
}