package eu.isygoit.service;

import eu.isygoit.com.rest.controller.impl.tenancy.IImageTenantServiceOperations;
import eu.isygoit.model.Department;

/**
 * Image upload / retrieval service for {@link Department}.
 * <p>Mirrors {@link IStudentImageService} for consistency across the studio domain.
 */
public interface IDepartmentImageService extends IImageTenantServiceOperations<Long, Department> {
}