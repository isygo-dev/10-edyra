package eu.isygoit.service;

import eu.isygoit.com.rest.controller.impl.tenancy.IImageTenantServiceOperations;
import eu.isygoit.model.Student;

/**
 * Image upload / retrieval service for {@link Student}.
 * <p>
 * Mirrors {@link IInstitutionImageService} for consistency across the studio domain.
 */
public interface IStudentImageService extends IImageTenantServiceOperations<Long, Student> {
}