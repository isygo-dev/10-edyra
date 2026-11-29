package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.IMultiFileTenantServiceOperations;
import eu.isygoit.model.Student;

/**
 * Multi-file upload / retrieval service for {@link Student}.
 * <p>
 * Mirrors {@link IInstitutionMultiFileService} for consistency across the studio domain.
 */
public interface IStudentMultiFileService extends IMultiFileTenantServiceOperations<Long, Student> {
}