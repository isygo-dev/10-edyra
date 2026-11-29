package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IFileTenantServiceOperations;
import eu.isygoit.model.Student;

/**
 * Single-file upload / retrieval service for {@link Student}.
 * <p>
 * Mirrors {@link IInstitutionFileService} for consistency across the studio domain.
 */
public interface IStudentFileService extends IFileTenantServiceOperations<Long, Student> {
}