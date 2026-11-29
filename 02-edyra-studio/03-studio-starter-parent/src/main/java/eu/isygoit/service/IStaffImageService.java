package eu.isygoit.service;

import eu.isygoit.com.rest.controller.impl.tenancy.IImageTenantServiceOperations;
import eu.isygoit.model.Staff;

/**
 * Image upload / retrieval service for {@link Staff}.
 * <p>
 * Mirrors {@link IInstitutionImageService} for consistency across the studio domain.
 */
public interface IStaffImageService extends IImageTenantServiceOperations<Long, Staff> {
}